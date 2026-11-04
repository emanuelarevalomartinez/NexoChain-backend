package com.nexo_chain.shared.exceptions;

public enum ErrorMessage {
    // ==================== 400 BAD REQUEST ====================
    COMPANY_ID_REQUIRED(400, "COMPANY_ID_REQUIRED", "Company ID is required"),
    IMAGE_REQUIRED(400, "IMAGE_REQUIRED", "Image file is required"),
    IMAGE_INVALID_TYPE(400, "IMAGE_INVALID_TYPE", "Only image files are allowed"),
    IMAGE_FILENAME_INVALID(400, "IMAGE_FILENAME_INVALID", "Invalid image file name"),
    INVALID_DATE_RANGE(400, "INVALID_DATE_RANGE", "Expiration date cannot be before manufacture date"),
    INVENTORY_MOVEMENT_INVALID_SIGN(400, "INVENTORY_MOVEMENT_INVALID_SIGN", "Movement quantity sign is invalid for the movement type"),
    INVENTORY_REFERENCE_REQUIRED(400, "INVENTORY_REFERENCE_REQUIRED", "A reference is required for this movement type"),
    SHIPMENT_ITEMS_REQUIRED(400, "SHIPMENT_ITEMS_REQUIRED", "A shipment must contain at least one item"),
    RECEIPT_ITEMS_REQUIRED(400, "RECEIPT_ITEMS_REQUIRED", "A receipt must contain at least one item"),
    TRANSFORMATION_INPUTS_REQUIRED(400, "TRANSFORMATION_INPUTS_REQUIRED", "A transformation must contain at least one input"),
    TRANSFORMATION_OUTPUTS_REQUIRED(400, "TRANSFORMATION_OUTPUTS_REQUIRED", "A transformation must contain at least one output"),
    INCIDENT_TARGET_REQUIRED(400, "INCIDENT_TARGET_REQUIRED", "An incident must reference a lot, a shipment or be of type OTHER"),
    INCIDENT_RESOLUTION_REQUIRED(400, "INCIDENT_RESOLUTION_REQUIRED", "A resolution is required to resolve an incident"),
    PRODUCT_COMPONENTS_REQUIRED(400, "PRODUCT_COMPONENTS_REQUIRED", "At least one product component is required"),

    // ==================== 401 UNAUTHORIZED ====================
    INVALID_CREDENTIALS(401, "INVALID_CREDENTIALS", "Invalid credentials"),
    JWT_EXPIRED(401, "JWT_EXPIRED", "Session has expired"),
    JWT_MALFORMED(401, "JWT_MALFORMED", "Invalid token"),
    JWT_UNSUPPORTED(401, "JWT_UNSUPPORTED", "Unsupported token"),
    JWT_INVALID_SIGNATURE(401, "JWT_INVALID_SIGNATURE", "Untrusted token"),
    JWT_EMPTY(401, "JWT_EMPTY", "No token provided"),
    JWT_INVALID_TYPE(401, "JWT_INVALID_TYPE", "Invalid token type"),
    UNAUTHORIZED(401, "UNAUTHORIZED", "Unauthorized access"),
    TOO_MANY_LOGIN_ATTEMPTS(429, "TOO_MANY_LOGIN_ATTEMPTS", "Too many login attempts, try again later"),
    REFRESH_TOKEN_REVOKED(401, "REFRESH_TOKEN_REVOKED", "Invalid session, please log in again"),

    // ==================== 403 FORBIDDEN ====================
    USER_INACTIVE(403, "USER_INACTIVE", "User is not activated"),
    ACCESS_DENIED(403, "ACCESS_DENIED", "You do not have access to this company's resources"),

    // ==================== 404 NOT FOUND ====================
    USER_NOT_FOUND_ID(404, "USER_NOT_FOUND_ID", "User with id not found"),
    USER_NOT_FOUND_EMAIL(404, "USER_NOT_FOUND_EMAIL", "User with email not found"),
    USER_HAS_DEPENDENCIES(409, "USER_HAS_DEPENDENCIES", "User has related records and cannot be deleted"),
    USER_NOT_FOUND_USERNAME(404, "USER_NOT_FOUND_USERNAME", "User with username not found"),
    COMPANY_NOT_FOUND_ID(404, "COMPANY_NOT_FOUND_ID", "Company with id not found"),
    PRODUCT_NOT_FOUND_ID(404, "PRODUCT_NOT_FOUND_ID", "Product with id not found"),
    PRODUCT_COMPONENT_NOT_FOUND_ID(404, "PRODUCT_COMPONENT_NOT_FOUND_ID", "Product component with id not found"),
    CATEGORY_NOT_FOUND_ID(404, "CATEGORY_NOT_FOUND_ID", "Category with id not found"),
    LOT_NOT_FOUND_ID(404, "LOT_NOT_FOUND_ID", "Lot with id not found"),
    LOT_STATUS_CHANGE_NOT_FOUND_ID(404, "LOT_STATUS_CHANGE_NOT_FOUND_ID", "Lot status change with id not found"),
    BOX_NOT_FOUND_ID(404, "BOX_NOT_FOUND_ID", "Box with id not found"),
    PALLET_NOT_FOUND_ID(404, "PALLET_NOT_FOUND_ID", "Pallet with id not found"),
    PALLET_BOX_NOT_FOUND_ID(404, "PALLET_BOX_NOT_FOUND_ID", "Box is not assigned to a pallet"),
    BOX_LOT_NOT_FOUND_ID(404, "BOX_LOT_NOT_FOUND_ID", "Lot is not assigned to the box"),
    INVENTORY_BALANCE_NOT_FOUND(404, "INVENTORY_BALANCE_NOT_FOUND", "Inventory balance not found"),
    SHIPMENT_NOT_FOUND_ID(404, "SHIPMENT_NOT_FOUND_ID", "Shipment with id not found"),
    SHIPMENT_ITEM_NOT_FOUND_ID(404, "SHIPMENT_ITEM_NOT_FOUND_ID", "Shipment item with id not found"),
    RECEIPT_NOT_FOUND_ID(404, "RECEIPT_NOT_FOUND_ID", "Receipt with id not found"),
    RECEIPT_ITEM_NOT_FOUND_ID(404, "RECEIPT_ITEM_NOT_FOUND_ID", "Receipt item with id not found"),
    TRANSFORMATION_NOT_FOUND_ID(404, "TRANSFORMATION_NOT_FOUND_ID", "Transformation with id not found"),
    TRANSFORMATION_INPUT_NOT_FOUND_ID(404, "TRANSFORMATION_INPUT_NOT_FOUND_ID", "Transformation input with id not found"),
    TRANSFORMATION_OUTPUT_NOT_FOUND_ID(404, "TRANSFORMATION_OUTPUT_NOT_FOUND_ID", "Transformation output with id not found"),
    INCIDENT_NOT_FOUND_ID(404, "INCIDENT_NOT_FOUND_ID", "Incident with id not found"),
    REMINDER_NOT_FOUND_ID(404, "REMINDER_NOT_FOUND_ID", "Reminder with id not found"),
    AUDIT_LOG_NOT_FOUND_ID(404, "AUDIT_LOG_NOT_FOUND_ID", "Audit log with id not found"),
    QR_TOKEN_NOT_FOUND(404, "QR_TOKEN_NOT_FOUND", "QR token does not belong to a lot, box or pallet"),
    IMAGE_NOT_FOUND(404, "IMAGE_NOT_FOUND", "Image not found"),

    // ==================== 409 CONFLICT ====================
    EMAIL_CONFLICT(409, "EMAIL_CONFLICT", "Email is already registered"),
    USERNAME_CONFLICT(409, "USERNAME_CONFLICT", "Username is already in use"),
    COMPANY_TAX_IDENTIFIER_CONFLICT(409, "COMPANY_TAX_IDENTIFIER_CONFLICT", "Tax identifier is already registered"),
    COMPANY_EMAIL_CONFLICT(409, "COMPANY_EMAIL_CONFLICT", "Company email is already registered"),
    COMPANY_PHONE_CONFLICT(409, "COMPANY_PHONE_CONFLICT", "Company phone is already registered"),
    COMPANY_NAME_CONFLICT(409, "COMPANY_NAME_CONFLICT", "Company name is already registered"),
    COMPANY_REQUIRED_FOR_ROLE(409, "COMPANY_REQUIRED_FOR_ROLE", "Company is required for this role"),
    COMPANY_NOT_ALLOWED_FOR_SUPER_ADMIN(409, "COMPANY_NOT_ALLOWED_FOR_SUPER_ADMIN", "Super admin cannot have a company assigned"),
    COMPANY_INACTIVE(409, "COMPANY_INACTIVE", "Company is not active"),
    COMPANY_HAS_DEPENDENCIES(409, "COMPANY_HAS_DEPENDENCIES", "Company has users, products, categories or lots and cannot be deleted"),
    PRODUCT_SKU_CONFLICT(409, "PRODUCT_SKU_CONFLICT", "SKU is already registered for this company"),
    PRODUCT_DIFFERENT_COMPANY(409, "PRODUCT_DIFFERENT_COMPANY", "Product must belong to the transformation company"),
    PRODUCT_INACTIVE(409, "PRODUCT_INACTIVE", "Product is not active"),
    PRODUCT_COMPONENT_CONFLICT(409, "PRODUCT_COMPONENT_CONFLICT", "This component is already assigned to the product"),
    PRODUCT_COMPONENT_DUPLICATED(409, "PRODUCT_COMPONENT_DUPLICATED", "The same component cannot appear twice in the request"),
    PRODUCT_COMPONENT_SELF_REFERENCE(409, "PRODUCT_COMPONENT_SELF_REFERENCE", "A product cannot be a component of itself"),
    PRODUCT_COMPONENT_DIFFERENT_COMPANY(409, "PRODUCT_COMPONENT_DIFFERENT_COMPANY", "Both products must belong to the same company"),
    PRODUCT_HAS_LOTS(409, "PRODUCT_HAS_LOTS", "Product has lots assigned and cannot be deleted"),
    PRODUCT_USED_AS_COMPONENT(409, "PRODUCT_USED_AS_COMPONENT", "Product is used as a component of another product and cannot be deleted"),
    CATEGORY_NAME_CONFLICT(409, "CATEGORY_NAME_CONFLICT", "Category name is already registered for this company"),
    CATEGORY_INACTIVE(409, "CATEGORY_INACTIVE", "Category is not active"),
    CATEGORY_DIFFERENT_COMPANY(409, "CATEGORY_DIFFERENT_COMPANY", "Category must belong to the same company as the product"),
    CATEGORY_IN_USE(409, "CATEGORY_IN_USE", "Category has products assigned and cannot be modified or deleted"),
    LOT_CODE_CONFLICT(409, "LOT_CODE_CONFLICT", "Lot code is already registered for this company"),
    LOT_HAS_INVENTORY_RECORDS(409, "LOT_HAS_INVENTORY_RECORDS", "Lot has inventory records and cannot be deleted"),
    LOT_HAS_DEPENDENCIES(409, "LOT_HAS_DEPENDENCIES", "Lot has related traceability records and cannot be deleted"),
    LOT_STATUS_UNCHANGED(409, "LOT_STATUS_UNCHANGED", "Lot already has the requested status"),
    BOX_CODE_CONFLICT(409, "BOX_CODE_CONFLICT", "Box code is already registered"),
    PALLET_CODE_CONFLICT(409, "PALLET_CODE_CONFLICT", "Pallet code is already registered"),
    BOX_ALREADY_IN_PALLET(409, "BOX_ALREADY_IN_PALLET", "Box is already assigned to a pallet"),
    BOX_PALLET_DIFFERENT_COMPANY(409, "BOX_PALLET_DIFFERENT_COMPANY", "Box and pallet must belong to the same company"),
    BOX_LOT_CONFLICT(409, "BOX_LOT_CONFLICT", "Lot is already assigned to the box"),
    BOX_LOT_DIFFERENT_COMPANY(409, "BOX_LOT_DIFFERENT_COMPANY", "Box and lot must belong to the same company"),
    INSUFFICIENT_STOCK(409, "INSUFFICIENT_STOCK", "Insufficient stock to perform this operation"),
    PALLET_HAS_BOXES(409, "PALLET_HAS_BOXES", "Pallet has boxes assigned and cannot be deleted"),
    BOX_HAS_LOTS(409, "BOX_HAS_LOTS", "Box has lots assigned and cannot be deleted"),
    BOX_HAS_PALLET(409, "BOX_HAS_PALLET", "Box is assigned to a pallet and cannot be deleted"),
    SHIPMENT_CODE_CONFLICT(409, "SHIPMENT_CODE_CONFLICT", "Shipment code is already registered"),
    SHIPMENT_SAME_COMPANY(409, "SHIPMENT_SAME_COMPANY", "Origin and destination companies must be different"),
    SHIPMENT_NOT_DRAFT(409, "SHIPMENT_NOT_DRAFT", "Only draft shipments can be modified"),
    SHIPMENT_ALREADY_DISPATCHED(409, "SHIPMENT_ALREADY_DISPATCHED", "Shipment has already been dispatched"),
    SHIPMENT_NOT_DISPATCHED(409, "SHIPMENT_NOT_DISPATCHED", "Shipment has not been dispatched"),
    SHIPMENT_HAS_RECEIPTS(409, "SHIPMENT_HAS_RECEIPTS", "Shipment has receipts and cannot be deleted"),
    SHIPMENT_ITEM_CONFLICT(409, "SHIPMENT_ITEM_CONFLICT", "This lot is already included in the shipment"),
    SHIPMENT_DESTINATION_DIFFERENT_COMPANY(409, "SHIPMENT_DESTINATION_DIFFERENT_COMPANY", "Destination company is not valid"),
    RECEIPT_CODE_CONFLICT(409, "RECEIPT_CODE_CONFLICT", "Receipt code is already registered"),
    RECEIPT_ALREADY_FINAL(409, "RECEIPT_ALREADY_FINAL", "The shipment already has a final receipt"),
    RECEIPT_SHIPMENT_NOT_DISPATCHED(409, "RECEIPT_SHIPMENT_NOT_DISPATCHED", "Receipts can only be created for dispatched shipments"),
    RECEIPT_ITEM_NOT_IN_SHIPMENT(409, "RECEIPT_ITEM_NOT_IN_SHIPMENT", "Receipt item does not belong to the shipment"),
    RECEIPT_ITEM_DUPLICATED(409, "RECEIPT_ITEM_DUPLICATED", "The same shipment item cannot appear twice in one receipt"),
    RECEIPT_QUANTITY_EXCEEDS_DISPATCHED(409, "RECEIPT_QUANTITY_EXCEEDS_DISPATCHED", "Received quantity exceeds the pending dispatched quantity"),
    TRANSFORMATION_CODE_CONFLICT(409, "TRANSFORMATION_CODE_CONFLICT", "Transformation code is already registered"),
    TRANSFORMATION_INPUT_CONFLICT(409, "TRANSFORMATION_INPUT_CONFLICT", "The same lot cannot be used twice as an input"),
    TRANSFORMATION_OUTPUT_LOT_CONFLICT(409, "TRANSFORMATION_OUTPUT_LOT_CONFLICT", "Output lot code is already registered for this company"),
    TRANSFORMATION_ALREADY_CANCELLED(409, "TRANSFORMATION_ALREADY_CANCELLED", "Transformation is already cancelled"),
    TRANSFORMATION_CANNOT_CANCEL(409, "TRANSFORMATION_CANNOT_CANCEL", "Transformation cannot be cancelled because its output stock is no longer available"),
    INCIDENT_CODE_CONFLICT(409, "INCIDENT_CODE_CONFLICT", "Incident code is already registered"),
    INCIDENT_ALREADY_RESOLVED(409, "INCIDENT_ALREADY_RESOLVED", "Incident is already resolved"),
    INCIDENT_INVALID_REFERENCE(409, "INCIDENT_INVALID_REFERENCE", "The referenced lot, shipment or receipt is not accessible for this company"),
    LOT_NOT_AVAILABLE(409, "LOT_NOT_AVAILABLE", "Lot is not available for this operation"),
    LOT_NOT_IN_COMPANY_INVENTORY(409, "LOT_NOT_IN_COMPANY_INVENTORY", "Lot has no inventory balance for this company"),

    // ==================== 500 INTERNAL SERVER ERROR ====================
    INTERNAL_ERROR(500, "INTERNAL_ERROR", "Internal server error"),
    IMAGE_STORAGE_ERROR(500, "IMAGE_STORAGE_ERROR", "Image could not be stored"),

    // ==================== 503 SERVICE UNAVAILABLE ====================
    ;


    private final String message;
    private final String type;
    private final int status;

    ErrorMessage() {
        this.status = 409;
        this.type = "APPLICATION_EXCEPTION";
        this.message = "Invalid or poorly formatted data.";
    }

    ErrorMessage(int status, String type, String message) {
        this.status = status;
        this.type = type;
        this.message = message;
    }

    public String getMessage() { return message; }
    public String getType() { return type; }
    public int getStatus() { return status; }

}
