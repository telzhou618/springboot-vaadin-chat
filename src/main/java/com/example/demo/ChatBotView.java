package com.example.demo;


import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.Scroller;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.time.Instant;
import java.util.UUID;

@PageTitle("Chat Bot")
@RouteAlias(value = "", layout = MainLayout.class)
@Route(value = "chat-bot", layout = MainLayout.class)
//@Menu(order = 0, icon = LineAwesomeIconUrl.ROBOT_SOLID)
public class ChatBotView extends Composite<VerticalLayout> {

    private final ChatService chatService;
    private final MessageList messageList;
    private final Scroller scroller;
    private final MessageInput messageInput;
    private final String chatId = UUID.randomUUID().toString();

    public ChatBotView(ChatService chatService) {
        this.chatService = chatService;

        //Create a scrolling MessageList
        messageList = new MessageList();
        messageList.setMarkdown(true);
        scroller = new Scroller(messageList);
        scroller.setSizeFull();
        getContent().addAndExpand(scroller);

        addWelcomeMessage();

        //create a MessageInput and set a submit-listener
        messageInput = new MessageInput();
        messageInput.addSubmitListener(this::onSubmit);
        messageInput.setWidthFull();

        getContent().add(messageInput);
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
}