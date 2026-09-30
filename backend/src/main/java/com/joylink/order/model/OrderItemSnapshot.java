package com.joylink.order.model;

import java.math.BigDecimal;

/** rental_order_item 写入模型及查询投影。 */
public class OrderItemSnapshot {

    private Long id;
    private Long orderId;
    private Long gameId;
    private String gameName;
    private BigDecimal dailyRent;
    private BigDecimal deposit;
    private BigDecimal rentSubtotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getGameName() { return gameName; }
    public void setGameName(String gameName) { this.gameName = gameName; }
    public BigDecimal getDailyRent() { return dailyRent; }
    public void setDailyRent(BigDecimal dailyRent) { this.dailyRent = dailyRent; }
    public BigDecimal getDeposit() { return deposit; }
    public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }
    public BigDecimal getRentSubtotal() { return rentSubtotal; }
    public void setRentSubtotal(BigDecimal rentSubtotal) { this.rentSubtotal = rentSubtotal; }
}
