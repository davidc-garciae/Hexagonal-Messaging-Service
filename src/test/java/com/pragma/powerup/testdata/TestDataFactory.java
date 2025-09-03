package com.pragma.powerup.testdata;

import java.util.Optional;

/**
 * Test Data Factory for Messaging Service
 * Creates standardized test data for SMS, OrderEvents, and Twilio integration
 */
public class TestDataFactory {

    // ============================================
    // PHONE NUMBERS - TEST FORMATS
    // ============================================

    public static final String VALID_PHONE_US = "+18777804236";
    public static final String VALID_PHONE_CO = "+573001234567";
    public static final String VALID_PHONE_ES = "+34612345678";
    public static final String INVALID_PHONE_NO_PLUS = "18777804236";
    public static final String INVALID_PHONE_SHORT = "+1877";
    public static final String EMPTY_PHONE = "";

    // ============================================
    // SMS MESSAGES - TEST CONTENT
    // ============================================

    public static final String SMS_MESSAGE_SIMPLE = "Test message";
    public static final String SMS_MESSAGE_ORDER_READY = "Order #123 is ready. PIN: 1234";
    public static final String SMS_MESSAGE_LONG = "This is a very long SMS message that might exceed normal limits but should still be handled properly by our system";
    public static final String EMPTY_MESSAGE = "";

    // ============================================
    // ORDER EVENT DATA
    // ============================================

    public static final Long ORDER_ID_STANDARD = 123L;
    public static final Long ORDER_ID_LARGE = 999999999L;
    public static final Long CUSTOMER_ID_STANDARD = 456L;
    public static final Long CUSTOMER_ID_NON_EXISTENT = 999L;
    public static final String ORDER_PIN = "1234";
    public static final String ORDER_PIN_COMPLEX = "AB89";

    // ============================================
    // TWILIO PROVIDER DATA
    // ============================================

    public static final String TWILIO_MESSAGE_SID = "SMxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx";
    public static final String TWILIO_ERROR_MESSAGE = "Invalid phone number";
    public static final String PROVIDER_SUCCESS_ID = "sid-12345";

    // ============================================
    // SMS REQUEST DTO FACTORY METHODS
    // ============================================

    public static class SmsRequest {
        public static SmsRequestDto valid() {
            return createSmsRequest(VALID_PHONE_US, SMS_MESSAGE_SIMPLE);
        }

        public static SmsRequestDto withInvalidPhone() {
            return createSmsRequest(INVALID_PHONE_NO_PLUS, SMS_MESSAGE_SIMPLE);
        }

        public static SmsRequestDto withEmptyMessage() {
            return createSmsRequest(VALID_PHONE_US, EMPTY_MESSAGE);
        }

        public static SmsRequestDto withLongMessage() {
            return createSmsRequest(VALID_PHONE_US, SMS_MESSAGE_LONG);
        }

        public static SmsRequestDto custom(String phone, String message) {
            return createSmsRequest(phone, message);
        }

        private static SmsRequestDto createSmsRequest(String phone, String message) {
            SmsRequestDto dto = new SmsRequestDto();
            dto.setPhone(phone);
            dto.setMessage(message);
            return dto;
        }
    }

    // ============================================
    // ORDER READY EVENT FACTORY METHODS
    // ============================================

    public static class OrderEvent {
        public static OrderReadyEventData standard() {
            return new OrderReadyEventData(ORDER_ID_STANDARD, CUSTOMER_ID_STANDARD, ORDER_PIN);
        }

        public static OrderReadyEventData withLargeOrderId() {
            return new OrderReadyEventData(ORDER_ID_LARGE, CUSTOMER_ID_STANDARD, ORDER_PIN);
        }

        public static OrderReadyEventData withNonExistentCustomer() {
            return new OrderReadyEventData(ORDER_ID_STANDARD, CUSTOMER_ID_NON_EXISTENT, ORDER_PIN);
        }

        public static OrderReadyEventData withComplexPin() {
            return new OrderReadyEventData(ORDER_ID_STANDARD, CUSTOMER_ID_STANDARD, ORDER_PIN_COMPLEX);
        }

        public static OrderReadyEventData custom(Long orderId, Long customerId, String pin) {
            return new OrderReadyEventData(orderId, customerId, pin);
        }
    }

    // ============================================
    // USER SERVICE RESPONSES
    // ============================================

    public static class UserService {
        public static Optional<String> phoneFound() {
            return Optional.of(VALID_PHONE_US);
        }

        public static Optional<String> phoneNotFound() {
            return Optional.empty();
        }

        public static Optional<String> internationalPhone() {
            return Optional.of(VALID_PHONE_ES);
        }

        public static Optional<String> customPhone(String phone) {
            return Optional.of(phone);
        }
    }

    // ============================================
    // SMS MESSAGES FORMATTED
    // ============================================

    public static class SmsMessages {
        public static String orderReady(Long orderId, String pin) {
            return String.format("Order #%d is ready. PIN: %s", orderId, pin);
        }

        public static String orderReadyStandard() {
            return orderReady(ORDER_ID_STANDARD, ORDER_PIN);
        }

        public static String orderReadyWithLargeId() {
            return orderReady(ORDER_ID_LARGE, ORDER_PIN);
        }

        public static String orderReadyWithComplexPin() {
            return orderReady(ORDER_ID_STANDARD, ORDER_PIN_COMPLEX);
        }
    }

    // ============================================
    // HELPER DATA CLASSES
    // ============================================

    public static class OrderReadyEventData {
        public final Long orderId;
        public final Long customerId;
        public final String pin;

        public OrderReadyEventData(Long orderId, Long customerId, String pin) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.pin = pin;
        }
    }

    // ============================================
    // DTO CREATION HELPERS
    // ============================================

    // Using the actual DTO class for testing
    public static class SmsRequestDto {
        private String phone;
        private String message;
        private String type;

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }
}
