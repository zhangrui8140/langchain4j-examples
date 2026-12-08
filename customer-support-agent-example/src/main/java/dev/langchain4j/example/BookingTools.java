package dev.langchain4j.example;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.example.booking.Booking;
import dev.langchain4j.example.booking.BookingService;
import org.springframework.stereotype.Component;

/**
 * 预订工具类
 * <p>
 * 提供与预订相关的工具方法，供 AI 客户支持代理调用。
 * 包括获取预订详情和取消预订等功能。
 * </p>
 * 
 * <p>工具方法：</p>
 * <ul>
 *   <li>getBookingDetails - 获取用户预订详情</li>
 *   <li>cancelBooking - 取消用户预订</li>
 * </ul>
 * 
 * <p>这些方法通过 @Tool 注解标记，使 AI 模型能够识别并调用它们来执行实际的业务操作。</p>
 */
@Component
public class BookingTools {

    private final BookingService bookingService;

    /**
     * 构造函数
     * 
     * @param bookingService 预订服务实例
     */
    public BookingTools(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /**
     * 获取预订详情
     * 
     * <p>根据预订号和客户姓名查询预订信息。</p>
     * 
     * @param bookingNumber 预订号
     * @param customerName 客户名字
     * @param customerSurname 客户姓氏
     * @return 预订详情对象
     */
    @Tool
    public Booking getBookingDetails(String bookingNumber, String customerName, String customerSurname) {
        return bookingService.getBookingDetails(bookingNumber, customerName, customerSurname);
    }

    /**
     * 取消预订
     * 
     * <p>根据预订号和客户姓名取消预订。</p>
     * 
     * @param bookingNumber 预订号
     * @param customerName 客户名字
     * @param customerSurname 客户姓氏
     */
    @Tool
    public void cancelBooking(String bookingNumber, String customerName, String customerSurname) {
        bookingService.cancelBooking(bookingNumber, customerName, customerSurname);
    }
}
