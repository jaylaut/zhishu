package com.jay.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.JsonNode;

//工具使用声明
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Tool(
        String type,
        FunctionDef function
) {
    public static Tool function(String name, String description, JsonNode parameterSchema){
        return new Tool("function",new FunctionDef(name,description,parameterSchema));
    }

    public record FunctionDef(String name,String description,JsonNode parameters){}
}
