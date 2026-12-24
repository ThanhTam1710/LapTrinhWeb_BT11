package vn.iotstar.bt11.controller;
import java.text.Normalizer;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import vn.iotstar.bt11.model.ChatMessage;
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {
 private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();
 private final ObjectMapper json = new ObjectMapper();
 private final ProductAssistant assistant = new ProductAssistant();
 private String now() { return LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")); }
 @Override public void afterConnectionEstablished(WebSocketSession session) throws Exception {
  sessions.add(session);
  send(session, new ChatMessage("ShopBot", "Xin chào! Mình là trợ lý tư vấn sản phẩm. Bạn có thể hỏi về laptop, điện thoại, tai nghe hoặc gõ ‘danh sách sản phẩm’ để xem catalog nhé.", "BOT", now()));
 }
 @Override protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
  JsonNode body = json.readTree(message.getPayload());
  String sender = body.path("sender").asText("Khách hàng").trim();
  String content = body.path("content").asText("").trim();
  if (sender.isBlank() || content.isBlank() || content.length() > 2000) return;
  sender = sender.substring(0, Math.min(sender.length(), 40));
  broadcast(new ChatMessage(sender, content, "CHAT", now()));
  send(session, new ChatMessage("ShopBot", assistant.reply(content), "BOT", now()));
 }
 private void broadcast(ChatMessage message) throws Exception {
  TextMessage outgoing = new TextMessage(json.writeValueAsString(message));
  for (WebSocketSession peer : sessions) if (peer.isOpen()) synchronized (peer) { peer.sendMessage(outgoing); }
 }
 private void send(WebSocketSession session, ChatMessage message) throws Exception {
  if (session.isOpen()) synchronized (session) { session.sendMessage(new TextMessage(json.writeValueAsString(message))); }
 }
 @Override public void afterConnectionClosed(WebSocketSession session, CloseStatus status) { sessions.remove(session); }
 private static class ProductAssistant {
  private record Product(String name, String category, String price, String description, String stock) {}
  private final Product[] products = {
   new Product("Laptop Asus Vivobook 15", "Laptop", "15.990.000đ", "Core i5, RAM 16GB, SSD 512GB, màn hình 15.6 inch; phù hợp học tập và văn phòng.", "Còn hàng"),
   new Product("Laptop Lenovo IdeaPad Slim 3", "Laptop", "13.490.000đ", "Ryzen 5, RAM 16GB, SSD 512GB, nhẹ và pin tốt cho nhu cầu di chuyển.", "Còn hàng"),
   new Product("Điện thoại Samsung Galaxy A55", "Điện thoại", "8.990.000đ", "Màn hình AMOLED 6.6 inch, RAM 8GB, bộ nhớ 128GB, camera chính 50MP.", "Còn hàng"),
   new Product("Điện thoại iPhone 15", "Điện thoại", "17.990.000đ", "Màn hình OLED 6.1 inch, chip A16, camera kép 48MP, bộ nhớ 128GB.", "Còn hàng"),
   new Product("Tai nghe Sony WH-CH520", "Tai nghe", "1.290.000đ", "Tai nghe Bluetooth chụp tai, pin nghe nhạc đến khoảng 50 giờ.", "Còn hàng"),
   new Product("Chuột Logitech M650", "Phụ kiện", "690.000đ", "Chuột không dây yên tĩnh, kết nối Bluetooth hoặc đầu thu USB.", "Còn hàng")
  };
  private String norm(String s) { return Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}+", "").replace('đ','d'); }
  String reply(String query) {
   String q = norm(query);
   if (q.contains("danh sach") || q.contains("san pham") || q.contains("co gi") || q.contains("catalog")) {
    StringBuilder out = new StringBuilder("Shop hiện có các sản phẩm:\n");
    for (Product p : products) out.append("• ").append(p.name()).append(" — ").append(p.price()).append("\n");
    return out.append("Bạn muốn xem chi tiết sản phẩm nào?").toString();
   }
   for (Product p : products) {
    String name = norm(p.name());
    String[] words = name.split(" ");
    boolean match = q.contains(name) || (q.contains("laptop") && p.category().equals("Laptop")) || (q.contains("dien thoai") && p.category().equals("Điện thoại")) || (q.contains("tai nghe") && p.category().equals("Tai nghe")) || (q.contains("chuot") && p.name().contains("Chuột"));
    if (!match) { int hits=0; for(String word:words) if(word.length()>2 && q.contains(word)) hits++; match=hits>=2; }
    if (match) return p.name()+"\nGiá tham khảo: "+p.price()+"\nTình trạng: "+p.stock()+"\n"+p.description()+"\nBạn muốn tư vấn thêm về sản phẩm này không?";
   }
   if(q.contains("xin chao")||q.equals("hi")||q.contains("hello")) return "Chào bạn! Bạn đang quan tâm laptop, điện thoại, tai nghe hay phụ kiện? Mình có thể gửi giá và thông tin chi tiết.";
   return "Mình chưa tìm thấy sản phẩm khớp với câu hỏi. Bạn thử hỏi ‘danh sách sản phẩm’, ‘giá laptop Asus’ hoặc ‘thông tin iPhone 15’ nhé.";
  }
 }
}
