package com.albinos.ordering.domain.model;


public class ErrorMessages {

    public static final String VALIDATION_ERROR_EMAIL_IS_INVALID = "Email is invalid";
    public static final String VALIDATION_ERROR_BIRTHDATE_MUST_IN_PAST = "BirthDate must be a past date";
    public static final String VALIDATION_ERROR_FULLNAME_IS_NULL = "FullName cannot be null";
    public static final String VALIDATION_ERROR_FULLNAME_IS_BLANK = "FullName cannot be blank";
    public static final String VALIDATION_ERROR_QUANTITY_IS_NEGATIVE = "Quantity cannot be negative";
    public static final String VALIDATION_ERROR_QUANTITY_MUST_BE_AT_LEAST_ONE = "Quantity must be at least one";
    public static final String VALIDATION_ERROR_MONEY_IS_NEGATIVE = "Money cannot be negative";
    public static final String VALIDATION_ERROR_DOCUMENT_IS_NULL = "Document cannot be null";
    public static final String VALIDATION_ERROR_DOCUMENT_IS_BLANK = "Document cannot be blank";
    public static final String VALIDATION_ERROR_PHONE_IS_NULL = "Phone cannot be null";
    public static final String VALIDATION_ERROR_PHONE_IS_BLANK = "Phone cannot be blank";

    public static final String ERROR_CUSTOMER_ARCHIVED = "Customer is archived it cannot be changed";

    public static final String ERROR_ORDER_STATUS_CANNOT_BE_CHANGED = "Cannot change order %s status from %s to %s";

    public static final String ERROR_ORDER_DELIVERY_DATE_CANNOT_BE_IN_THE_PAST
            = "Order %s expected delivery date cannot be in the past";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_HAS_NO_ITEMS
            = "Order %s cannot be placed, it has no items";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_HAS_NO_SHIPPING_INFO
            = "Order %s cannot be placed, it has no shipping info";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_HAS_NO_BILLING_INFO
            = "Order %s cannot be placed, it has no billing info";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_INVALID_SHIPPING_COST
            = "Order %s cannot be placed, it has no shipping cost";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_INVALID_DELIVERY_DATE
            = "Order %s cannot be placed, it has no delivery date";

    public static final String ERROR_ORDER_CANNOT_BE_PLACED_HAS_NO_PAYMENT_METHOD
            = "Order %s cannot be placed, it has no payment method";
    public static final String ERROR_ORDER_DOES_NOT_CONTAIN_ITEM = "Order %s does not contain item %s";
    public static final String ERROR_PRODUCT_IS_OUT_OF_STOCK = "Order %s";
    public static final String ERROR_ORDER_CANNOT_BE_EDITED = "Order %s with status %s cannot be edited";
    public static final String ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_ITEM = "ShoppingCart %s does not contain item %s";
    public static final String ERROR_SHOPPING_CART_ITEM_INCOMPATIBLE_PRODUCT
            = "ShoppingCartItem %s is not compatible with product %s";
    public static final String ERROR_SHOPPING_CART_CANT_PROCEED_TO_CHECKOUT
            = "ShoppingCart %s cannot proceed to checkout";
    public static final String ERROR_CUSTOMER_NOT_FOUND = "Customer %s not found";
    public static final String ERROR_CUSTOMER_ALREADY_HAVE_SHOPPING_CART = "Customer %s already has a shopping cart";
    public static final String ERROR_SHOPPING_CART_DOES_NOT_CONTAIN_PRODUCT = "ShoppingCart %s does not contain product %s";
}
