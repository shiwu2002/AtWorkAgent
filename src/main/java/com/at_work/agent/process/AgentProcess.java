package com.at_work.agent.process;

import org.springframework.beans.factory.annotation.Autowired;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.at_work.agent.actAgent.Agent;

public class AgentProcess {

    @Autowired
    private Agent agent;

    public String process(String prompt) {

        try {
            ReactAgent reactAgent = agent.getAgent();
            reactAgent.instruction(prompt);
        } catch (Exception e) {
        }
        
        return null;
    }
}