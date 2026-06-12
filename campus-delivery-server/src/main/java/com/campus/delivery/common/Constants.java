package com.campus.delivery.common;

public class Constants {

    // 用户类型
    public static final class UserType {
        public static final int STUDENT = 1;
        public static final int MERCHANT = 2;
        public static final int RIDER = 3;
        public static final int ADMIN = 4;
    }

    // 订单状态
    public static final class OrderStatus {
        public static final int PENDING_PAYMENT = 0;
        public static final int PAID = 1;
        public static final int ACCEPTED = 2;
        public static final int WAITING_ACCEPT = 6;
        public static final int WAITING_DELIVERY = 7;
        public static final int DELIVERING = 3;
        public static final int COMPLETED = 4;
        public static final int CANCELLED = 5;
    }

    // 菜品状态
    public static final class DishStatus {
        public static final int ON_SALE = 1;
        public static final int OFF_SALE = 0;
    }

    // 支付方式
    public static final class PayType {
        public static final int WECHAT = 1;
        public static final int ALIPAY = 2;
        public static final int BALANCE = 3;
    }

    // 配送状态
    public static final class DeliveryStatus {
        public static final int WAITING = 0;
        public static final int PICKED_UP = 1;
        public static final int DELIVERING = 2;
        public static final int COMPLETED = 3;
    }
}
