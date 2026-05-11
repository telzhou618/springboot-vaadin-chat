package com.example.demo.ai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class WeatherTools {

    @Tool(description = "获取指定城市的天气情况")
    public String getWeather(@ToolParam(description = "城市名称, 如 '杭州'") String city) {
        return city + "的天气是：晴天，25°C";
    }
}