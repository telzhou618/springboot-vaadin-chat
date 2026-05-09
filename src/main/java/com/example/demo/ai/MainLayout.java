package com.example.demo.ai;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;

public class MainLayout extends AppLayout {

    public MainLayout() {
        // 1. 顶部导航栏
        DrawerToggle toggle = new DrawerToggle();  // 侧边栏开关按钮

        H1 title = new H1("Ai聊天");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");

        addToNavbar(toggle, title);
        setPrimarySection(Section.DRAWER);
    }
}