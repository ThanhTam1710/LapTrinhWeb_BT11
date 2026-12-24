package vn.iotstar.bt11.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import vn.iotstar.bt11.controller.ChatWebSocketHandler;
@Configuration @EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
 private final ChatWebSocketHandler handler;
 public WebSocketConfig(ChatWebSocketHandler handler) { this.handler = handler; }
 @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) { registry.addHandler(handler, "/ws-chat").setAllowedOriginPatterns("*"); }
}
