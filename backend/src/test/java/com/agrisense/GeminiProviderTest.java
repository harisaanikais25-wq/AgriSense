package com.agrisense;
import com.agrisense.service.GeminiProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
class GeminiProviderTest {
    @Test void parsesStructuredResponseAndSendsContext()throws Exception{
        ObjectMapper mapper=new ObjectMapper();
        AtomicReference<String> payload=new AtomicReference<>(),header=new AtomicReference<>();
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/models/demo:generateContent",exchange->{
            payload.set(new String(exchange.getRequestBody().readAllBytes(),StandardCharsets.UTF_8));header.set(exchange.getRequestHeaders().getFirst("x-goog-api-key"));
            String text=mapper.writeValueAsString(Map.of("explanation","Review available context.","nextSteps",List.of("Check simulated data."),"limitations",List.of("Demo only.")));
            byte[] out=mapper.writeValueAsBytes(Map.of("candidates",List.of(Map.of("content",Map.of("parts",List.of(Map.of("text",text)))))));
            exchange.sendResponseHeaders(200,out.length);exchange.getResponseBody().write(out);exchange.close();
        });server.start();
        try{
            GeminiProvider provider=new GeminiProvider(mapper);
            ReflectionTestUtils.setField(provider,"key","fake-test-key");ReflectionTestUtils.setField(provider,"model","demo");ReflectionTestUtils.setField(provider,"url","http://127.0.0.1:"+server.getAddress().getPort()+"/models");
            var answer=provider.answer("What is missing?","Selected plot: fictional");
            assertEquals("Review available context.",answer.explanation());assertEquals("fake-test-key",header.get());
            assertTrue(payload.get().contains("Selected plot: fictional"));assertFalse(payload.get().contains("fake-test-key"));
        }finally{server.stop(0);}
    }
    @Test void rejectsMissingKey() {
        GeminiProvider provider=new GeminiProvider(new ObjectMapper());
        ReflectionTestUtils.setField(provider,"key","");
        assertThrows(IllegalStateException.class,()->provider.answer("question","context"));
    }
}
