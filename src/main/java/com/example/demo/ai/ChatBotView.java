package com.example.demo.ai;


import com.example.demo.ai.data.Message;
import com.example.demo.ai.service.ChatService;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@PageTitle("Chat Bot")
@RouteAlias(value = "", layout = MainLayout.class)
@Route(value = "chat-bot", layout = MainLayout.class)
public class ChatBotView extends Composite<VerticalLayout> implements BeforeEnterObserver, AfterNavigationObserver {

    private final ChatService chatService;
    private final MessageList messageList;
    private final Scroller scroller;
    private final MessageInput messageInput;
    private String chatId = UUID.randomUUID().toString();

    public ChatBotView(ChatService chatService) {
        this.chatService = chatService;
        //Create a scrolling MessageList
        scroller = new Scroller();
        scroller.setSizeFull();

        messageList = new MessageList();
        messageList.setMarkdown(true);
        scroller.setContent(messageList);

        //create a MessageInput and set a submit-listener
        messageInput = new MessageInput();
        messageInput.addSubmitListener(this::onSubmit);
        messageInput.setWidthFull();

        getContent().addAndExpand(scroller);
        getContent().add(messageInput);
    }


    private void loadChat() {
        List<MessageListItem> items = new ArrayList<>();

        // 加载历史消息
        List<Message> historyMessages = chatService.getHistoryMessages(chatId);
        for (Message msg : historyMessages) {
            MessageListItem item = new MessageListItem(
                    msg.getContent(),
                    msg.getTimestamp(),
                    msg.getSender()
            );
            item.setUserColorIndex("User".equals(msg.getSender()) ? 0 : 1);
            items.add(item);
        }

        // 设置消息列表
        messageList.setItems(items);
        messageInput.focus();
        messageInput.getElement()
                .setProperty("value", "");

        // 只在没有历史消息时显示欢迎信息
        if (historyMessages.isEmpty()) {
            addWelcomeMessage();
        }

        scrollToBottom();
    }

    private void scrollToBottom() {
        scroller.getElement().executeJs(
                "this.scrollTop = this.scrollHeight;"
        );
    }

    private void addWelcomeMessage() {
        MessageListItem welcome = new MessageListItem(
                "你好！我是智能助手，请问有什么可以帮您？",
                Instant.now(),
                "Bot"
        );
        welcome.setUserColorIndex(1);  // 设置助手头像颜色
        messageList.addItem(welcome);
    }

    private void onSubmit(MessageInput.SubmitEvent submitEvent) {
        messageInput.setEnabled(false);
        //create and handle a prompt message
        var promptMessage = new MessageListItem(submitEvent.getValue(), Instant.now(), "User");
        promptMessage.setUserColorIndex(0);
        messageList.addItem(promptMessage);

        //create and handle the response message
        var responseMessage = new MessageListItem("", Instant.now(), "Bot");
        responseMessage.setUserColorIndex(1);
        messageList.addItem(responseMessage);

        //append a response message to the existing UI
        var userPrompt = submitEvent.getValue();
        var uiOptional = submitEvent.getSource().getUI();
        uiOptional.ifPresent(ui -> {
            chatService.chatStream(userPrompt, chatId)
                    // 回答完成后的操作
                    .doOnComplete(() -> {
                        ui.access(() -> messageInput.setEnabled(true));
                    })
                    .doOnError(error -> {
                        ui.access(() -> responseMessage.setText("发生错误：" + error.getMessage()));
                    })
                    // 处理每个 tokens 逐字显示
                    .subscribe(token -> {
                        ui.access(() -> {
                                    responseMessage.appendText(token);
                                    scrollToBottom();
                                }
                        );
                    });
        });
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Location location = event.getLocation();
        QueryParameters queryParameters = location.getQueryParameters();
        Map<String, List<String>> parameters = queryParameters.getParameters();
        String chatId = parameters.getOrDefault("chatId", List.of(""))
                .get(0);
        if (chatId != null && !chatId.isEmpty()) {
            this.chatId = chatId;
        }
    }

    @Override
    public void afterNavigation(AfterNavigationEvent afterNavigationEvent) {
        loadChat();
    }
}