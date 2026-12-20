package com.agrisense;
import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.nio.file.*;
import java.sql.*;
import java.net.*;
import java.time.*;
import java.nio.charset.StandardCharsets;
import com.sun.net.httpserver.HttpServer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties={"app.gemini-key="})
@AutoConfigureMockMvc
class ApiIntegrationTest {
    static final EmbeddedPostgres DB=startDb();
    static final HttpServer WEATHER=weatherStub();
    static HttpServer weatherStub(){
        try{
            HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
            server.createContext("/forecast",x->{
                if(!x.getRequestURI().getQuery().contains("latitude=16.74")){x.sendResponseHeaders(503,-1);x.close();return;}
                LocalDate today=LocalDate.now(ZoneId.of("Asia/Kolkata"));
                String body="{\"current\":{\"temperature_2m\":26,\"precipitation\":0},\"daily\":{\"time\":[\""+today.minusDays(2)+"\",\""+today.minusDays(1)+"\",\""+today+"\",\""+today.plusDays(1)+"\"],\"temperature_2m_max\":[28,28,29,27],\"precipitation_sum\":[0,1,0,3],\"et0_fao_evapotranspiration\":[4,4,5,4]}}";
                byte[] bytes=body.getBytes(StandardCharsets.UTF_8);x.getResponseHeaders().set("Content-Type","application/json");x.sendResponseHeaders(200,bytes.length);x.getResponseBody().write(bytes);x.close();
            });
            server.start();return server;
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    static EmbeddedPostgres startDb(){
        try{
            EmbeddedPostgres db=EmbeddedPostgres.builder().setServerConfig("unix_socket_directories","").start();
            try(Connection c=db.getPostgresDatabase().getConnection();Statement s=c.createStatement()){
                s.execute(Files.readString(Path.of("../database/schema.sql")));s.execute(Files.readString(Path.of("../database/seed.sql")));
            }
            return db;
        }catch(Exception e){throw new ExceptionInInitializerError(e);}
    }
    @DynamicPropertySource static void db(DynamicPropertyRegistry r){r.add("spring.datasource.url",()->DB.getJdbcUrl("postgres","postgres"));r.add("spring.datasource.username",()->"postgres");r.add("spring.datasource.password",()->"");r.add("app.weather-url",()->"http://127.0.0.1:"+WEATHER.getAddress().getPort()+"/forecast");}
    @AfterAll static void close()throws Exception{WEATHER.stop(0);DB.close();}
    @Autowired MockMvc mvc;
    @Test void healthAndSeed()throws Exception{
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/api/farmers").header("X-Demo-User","1")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(5));
        mvc.perform(get("/api/plots").header("X-Demo-User","1")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
    }
    @Test void farmerScope()throws Exception{
        mvc.perform(get("/api/plots").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/api/plots/3").header("X-Demo-User","2")).andExpect(status().isForbidden());
        mvc.perform(get("/api/plots/999").header("X-Demo-User","2")).andExpect(status().isNotFound());
    }
    @Test void readingValidationAndGeneration()throws Exception{
        mvc.perform(post("/api/plots/1/readings").header("X-Demo-User","2").contentType("application/json")
            .content("{\"moisture\":120,\"temperature\":27,\"ph\":6.4,\"source\":\"SIMULATED\"}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.moisture").exists());
        mvc.perform(post("/api/plots/1/readings/simulate").header("X-Demo-User","2")).andExpect(status().isCreated()).andExpect(jsonPath("$.source").value("SIMULATED"));
    }
    @Test void weatherFailureRetainsDemo()throws Exception{
        mvc.perform(post("/api/plots/1/weather/refresh").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DEMO")).andExpect(jsonPath("$.records[0].source").value("DEMO"));
    }
    @Test void liveWeatherSuccessAndPersistence()throws Exception{
        mvc.perform(post("/api/plots/2/weather/refresh").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("LIVE")).andExpect(jsonPath("$.lastSuccessfulUpdate").exists()).andExpect(jsonPath("$.records.length()").value(4));
        mvc.perform(get("/api/plots/2/weather").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.records[2].et0").value(5.0)).andExpect(jsonPath("$.records[2].currentTemperature").value(26.0));
    }
    @Test void dashboardOverviewAndAdvisoryHistory()throws Exception{
        mvc.perform(get("/api/overview").header("X-Demo-User","1")).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(8));
        mvc.perform(get("/api/plots/1/dashboard").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.readings").isArray());
        mvc.perform(post("/api/plots/1/advisories").header("X-Demo-User","2")).andExpect(status().isCreated()).andExpect(jsonPath("$[0].dataUsed").exists());
        mvc.perform(get("/api/notifications").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$[0].message").exists());
    }
    @Test void aiMissingKeyFallback()throws Exception{
        mvc.perform(post("/api/plots/1/assistant").header("X-Demo-User","2").contentType("application/json")
            .content("{\"question\":\"Should I irrigate?\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FALLBACK")).andExpect(jsonPath("$.authoritativeRecommendation.action").exists());
    }
    @Test void createEditDeleteFarmAndPlot()throws Exception{
        var result=mvc.perform(post("/api/farms").header("X-Demo-User","2").contentType("application/json").content("{\"farmerId\":1,\"name\":\"Test farm\",\"location\":\"Athani\"}")).andExpect(status().isCreated()).andReturn();
        long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(result.getResponse().getContentAsString()).get("id").asLong();
        mvc.perform(put("/api/farms/"+id).header("X-Demo-User","2").contentType("application/json").content("{\"farmerId\":1,\"name\":\"Edited farm\",\"location\":\"Athani\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Edited farm"));
        String input="{\"farmId\":"+id+",\"name\":\"Test plot\",\"location\":\"Athani\",\"areaHectares\":1,\"latitude\":16.73,\"longitude\":75.06,\"soilType\":\"Loam\",\"irrigationMethod\":\"DRIP\",\"cropId\":1,\"stage\":\"INITIAL\",\"plantedOn\":\"2025-01-01\"}";
        var plot=mvc.perform(post("/api/plots").header("X-Demo-User","2").contentType("application/json").content(input)).andExpect(status().isCreated()).andReturn();
        long pid=new com.fasterxml.jackson.databind.ObjectMapper().readTree(plot.getResponse().getContentAsString()).path("plot").path("id").asLong();
        mvc.perform(get("/api/plots/"+pid+"/recommendation").header("X-Demo-User","2")).andExpect(status().isOk()).andExpect(jsonPath("$.action").value("REVIEW"));
        mvc.perform(delete("/api/plots/"+pid).header("X-Demo-User","2")).andExpect(status().isNoContent());
        mvc.perform(delete("/api/farms/"+id).header("X-Demo-User","2")).andExpect(status().isNoContent());
    }
}
