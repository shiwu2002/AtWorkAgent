package com.at_work.agent.tool;

import java.util.function.BiFunction;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.annotation.Autowired;

import com.at_work.agent.util.WordFileUtil;


public class WordTool implements BiFunction<String, ToolContext, String>{


    @Autowired
    private WordFileUtil wordFileUtil;

    @Override
    public String apply(String t, ToolContext u) {

        // wordFileUtil.createWordDocx(t,t,t);
        // 使用wordFileUtil进行Word文件操作
        return null;
    }
}

