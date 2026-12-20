package com.agrisense;
import com.agrisense.service.IrrigationEngine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class IrrigationEngineTest {
    final IrrigationEngine engine=new IrrigationEngine();
    IrrigationEngine.Inputs input(Double moisture,Double et0,Double nextRain,boolean stale){
        return new IrrigationEngine.Inputs(1.2,et0,moisture,20.0,35.0,2.0,1.0,nextRain,1.0,"DRIP",stale,false,false,"DEMO","SIMULATED");
    }
    @Test void calculatesEtcAndVolume(){
        var result=engine.calculate(input(15.0,5.0,0.0,false));
        assertEquals("IRRIGATE",result.action());assertEquals(6.0,result.etcMm(),0.001);
        assertEquals(5.2,result.netMm(),0.001);assertEquals(57777.78,result.grossLitres(),0.01);
    }
    @Test void waitsForWetSoil(){assertEquals("WAIT",engine.calculate(input(40.0,5.0,0.0,false)).action());}
    @Test void waitsForForecastRain(){assertEquals("WAIT",engine.calculate(input(15.0,5.0,10.0,false)).action());}
    @Test void missingEt0DoesNotInvent(){var r=engine.calculate(input(15.0,null,0.0,false));assertEquals("REVIEW",r.action());assertNull(r.etcMm());assertNull(r.grossLitres());assertTrue(r.missing().contains("today's ET0"));}
    @Test void lowMoistureAfterHeavyRainRequiresReview(){var i=new IrrigationEngine.Inputs(1.2,5.0,15.0,20.0,35.0,18.0,0.0,0.0,1.0,"DRIP",false,false,false,"DEMO","SIMULATED");assertEquals("REVIEW",engine.calculate(i).action());}
    @Test void staleReadingRequiresReview(){assertEquals("REVIEW",engine.calculate(input(15.0,5.0,0.0,true)).action());}
}
