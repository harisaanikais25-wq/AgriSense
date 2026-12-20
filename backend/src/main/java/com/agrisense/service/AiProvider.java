package com.agrisense.service;
import java.util.List;
public interface AiProvider {
    record Answer(String explanation,List<String> nextSteps,List<String> limitations){}
    Answer answer(String question,String plotContext) throws Exception;
}
