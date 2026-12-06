package com.jay.service;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.jay.dto.Tool;

import java.util.List;

/**
 * 工具清单
 */
public final class ChatTools {

    public static final List<Tool> MAIN_CHAT_TOOLS = List.of(queryExpenseStatus(),queryLeaveBalance());

    private ChatTools(){}

    private static Tool queryExpenseStatus(){
        ObjectNode schema = JsonNodeFactory.instance.objectNode();
        schema.put("type","object");
        ObjectNode props = schema.putObject("properties");
        ObjectNode expenseNo = props.putObject("expense_no");
        expenseNo.put("type","string");
        expenseNo.put("description","报销单号,格式如:BX202612060001。单号不明确时主动向用户提出，不要自己编造。");
        schema.set("required",JsonNodeFactory.instance.arrayNode().add("expense_no"));
        return Tool.function("query_expense_status",
                "根据报销单号查询报销审批进度。当用户询问某个具体报销单的进度、状态时调用。",
                schema);
    }

    private static Tool queryLeaveBalance(){
        ObjectNode schema = JsonNodeFactory.instance.objectNode();
        schema.put("type","object");
        schema.put("properties",JsonNodeFactory.instance.objectNode());
        return Tool.function("query_leaver_balance",
                "查询当前登录员工的年假、调休假等假期的余额。当用户询问假期余额、还剩几天时调用。",
                schema);
    }
}
