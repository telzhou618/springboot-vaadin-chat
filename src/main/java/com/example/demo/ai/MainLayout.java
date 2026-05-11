package com.example.demo.ai;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.RouterLink;

import java.util.UUID;

public class MainLayout extends AppLayout {

    public MainLayout() {
        // 1. 顶部导航栏
        DrawerToggle toggle = new DrawerToggle();  // 侧边栏开关按钮
        H1 title = new H1("Ai聊天");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");
        addToNavbar(toggle, title);
        addToDrawer(createSideNav());

        setPrimarySection(Section.DRAWER);
    }

    private VerticalLayout createSideNav() {
        var layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);

        Button button = new Button("新建会话", e -> {
            getUI().ifPresent(ui -> ui.navigate("chat-bot?sessionId=" + UUID.randomUUID()));
        });
        button.setWidthFull();

        layout.add(button);
        Scroller scroller = new Scroller();
        scroller.setContent(
                new VerticalLayout(
                        new RouterLink("如何学习 java ", ChatBotView.class),
                        new RouterLink("中国未来人后发展趋势如何", ChatBotView.class)
                )
        );

        layout.addAndExpand(scroller);
        return layout;
    }
}