package com.example.demo.ai;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.QueryParameters;

import java.util.UUID;

public class MainLayout extends AppLayout {

    public MainLayout() {
        // 1. 顶部导航栏
        DrawerToggle toggle = new DrawerToggle();  // 侧边栏开关按钮
        H1 title = new H1("Ai聊天");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("margin", "0");
        addToNavbar(toggle, title);

        // 2. 侧边栏
        SideNav nav = getSideNav();
        Scroller scroller = new Scroller(nav);
        addToDrawer(scroller);

        setPrimarySection(Section.DRAWER);
    }

    private SideNav getSideNav() {
        SideNav nav = new SideNav();
        nav.getElement().getStyle()
                .setTextAlign(Style.TextAlign.CENTER)
                .setMargin("10px");
        // 构造带参数的导航
        SideNavItem item = new SideNavItem("新建会话", ChatBotView.class);
        item.setQueryParameters(QueryParameters.of("sessionId", UUID.randomUUID().toString()));
        nav.addItem(item);
        return nav;
    }
}