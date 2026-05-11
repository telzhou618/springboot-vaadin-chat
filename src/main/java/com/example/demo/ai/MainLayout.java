package com.example.demo.ai;

import com.example.demo.ai.data.ChatSession;
import com.example.demo.ai.service.ChatSessionService;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.QueryParameters;
import com.vaadin.flow.router.RouterLink;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MainLayout extends AppLayout {
    private final ChatSessionService chatSessionService;

    public MainLayout(ChatSessionService chatSessionService) {
        this.chatSessionService = chatSessionService;
        // 1. 顶部导航栏
        DrawerToggle toggle = new DrawerToggle();  // 侧边栏开关按钮
        H1 title = new H1("智能助手");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");
        addToNavbar(toggle, title);
        addToDrawer(createSideNav());

        setPrimarySection(Section.DRAWER);
    }

    private VerticalLayout createSideNav() {
        // 侧边栏
        var layout = new VerticalLayout();
        layout.setWidthFull();
        layout.setAlignItems(FlexComponent.Alignment.CENTER);

        // 新建会话
        Button button = new Button("新建会话", e -> {
            getUI().ifPresent(ui -> ui.navigate("chat-bot?chatId=" + UUID.randomUUID()));
        });
        button.setWidthFull();
        layout.add(button);

        // 会话历史
        Scroller scroller = new Scroller();
        scroller.setWidthFull();
        List<RouterLink> routerLinks = getChatHistory().stream().map(session -> {
            RouterLink link = new RouterLink(session.getTitle(), ChatBotView.class);
            link.setQueryParameters(
                    QueryParameters.simple(
                            Map.of("chatId", session.getChatId())
                    ));
            return link;
        }).toList();
        scroller.setContent(new VerticalLayout(routerLinks.toArray(new RouterLink[0])));
        layout.addAndExpand(scroller);
        return layout;
    }

    private List<ChatSession> getChatHistory() {
        return chatSessionService.getAllSessions();
    }
}
