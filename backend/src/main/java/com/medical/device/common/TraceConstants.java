package com.medical.device.common;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public final class TraceConstants {

    private TraceConstants() {}

    public static final class Role {
        public static final String ADMIN = "ADMIN";
        public static final String SUPPLIER = "SUPPLIER";
        public static final String HOSPITAL = "HOSPITAL";
        public static final String REGULATOR = "REGULATOR";

        private Role() {}
    }

    public static final class OrgType {
        public static final String ADMIN = "ADMIN";
        public static final String SUPPLIER = "SUPPLIER";
        public static final String HOSPITAL = "HOSPITAL";
        public static final String REGULATOR = "REGULATOR";

        private OrgType() {}
    }

    public static final class DeviceStatus {
        public static final String PRODUCED = "PRODUCED";
        public static final String SUPPLIED = "SUPPLIED";
        public static final String IN_STOCK = "IN_STOCK";
        public static final String IN_USE = "IN_USE";
        public static final String BORROW_APPLYING = "BORROW_APPLYING";
        public static final String BORROWED = "BORROWED";
        public static final String RETURNING = "RETURNING";
        public static final String RETURNED = "RETURNED";
        public static final String MAINTENANCE = "MAINTENANCE";
        public static final String QUALITY_CHECK = "QUALITY_CHECK";
        public static final String DISINFECTION = "DISINFECTION";
        public static final String RECALLED = "RECALLED";
        public static final String SCRAPPED = "SCRAPPED";

        public static final Set<String> NOT_PURCHASABLE = new HashSet<>(Arrays.asList(
                IN_STOCK, IN_USE, BORROW_APPLYING, BORROWED, RETURNING, RETURNED,
                MAINTENANCE, QUALITY_CHECK, DISINFECTION, RECALLED, SCRAPPED));

        public static final Set<String> NOT_BORROWABLE = new HashSet<>(Arrays.asList(
                PRODUCED, SUPPLIED, BORROW_APPLYING, BORROWED, RETURNING,
                MAINTENANCE, QUALITY_CHECK, DISINFECTION, RECALLED, SCRAPPED));

        private DeviceStatus() {}
    }

    public static final class PurchaseStatus {
        public static final String APPLIED = "PURCHASE_APPLIED";
        public static final String APPROVED = "PURCHASE_APPROVED";
        public static final String REJECTED = "PURCHASE_REJECTED";
        public static final String RECEIVED = "PURCHASE_RECEIVED";

        private PurchaseStatus() {}
    }

    public static final class BorrowStatus {
        public static final String APPLIED = "BORROW_APPLIED";
        public static final String APPROVED = "BORROW_APPROVED";
        public static final String REJECTED = "BORROW_REJECTED";
        public static final String LENT_OUT = "LENT_OUT";
        public static final String RECEIVED = "BORROW_RECEIVED";
        public static final String RETURN_APPLIED = "RETURN_APPLIED";
        public static final String RETURN_CONFIRMED = "RETURN_CONFIRMED";

        private BorrowStatus() {}
    }

    public static final class EventType {
        public static final String DEVICE_REGISTER = "DEVICE_REGISTER";
        public static final String PURCHASE_APPLY = "PURCHASE_APPLY";
        public static final String PURCHASE_APPROVE = "PURCHASE_APPROVE";
        public static final String PURCHASE_REJECT = "PURCHASE_REJECT";
        public static final String PURCHASE_RECEIVE = "PURCHASE_RECEIVE";
        public static final String BORROW_APPLY = "BORROW_APPLY";
        public static final String BORROW_APPROVE = "BORROW_APPROVE";
        public static final String BORROW_REJECT = "BORROW_REJECT";
        public static final String DEVICE_LEND_OUT = "DEVICE_LEND_OUT";
        public static final String BORROW_RECEIVE = "BORROW_RECEIVE";
        public static final String RETURN_APPLY = "RETURN_APPLY";
        public static final String RETURN_CONFIRM = "RETURN_CONFIRM";
        public static final String DEVICE_MAINTENANCE = "DEVICE_MAINTENANCE";
        public static final String DEVICE_QUALITY_CHECK = "DEVICE_QUALITY_CHECK";
        public static final String DEVICE_DISINFECTION = "DEVICE_DISINFECTION";
        public static final String DEVICE_RECALL = "DEVICE_RECALL";
        public static final String DEVICE_SCRAP = "DEVICE_SCRAP";

        private EventType() {}
    }

    public static final class BusinessType {
        public static final String DEVICE = "DEVICE";
        public static final String PURCHASE = "PURCHASE";
        public static final String BORROW = "BORROW";
        public static final String MAINTENANCE = "MAINTENANCE";
        public static final String REGULATE = "REGULATE";

        private BusinessType() {}
    }

    public static final class ChainStatus {
        public static final String MOCK_SUCCESS = "MOCK_SUCCESS";
        public static final String CHAIN_SUCCESS = "CHAIN_SUCCESS";
        public static final String CHAIN_FAILED = "CHAIN_FAILED";
        public static final String PENDING = "PENDING";

        private ChainStatus() {}
    }
}
