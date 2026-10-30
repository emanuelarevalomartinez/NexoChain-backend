package com.nexo_chain.shared.files;

public enum ImageFolder {
    PRODUCTS("products"),
    LOTS("lots"),
    CATEGORIES("categories"),
    USERS("users"),
    COMPANIES("companies");

    private final String folderName;

    ImageFolder(String folderName) {
        this.folderName = folderName;
    }

    public String getFolderName() {
        return folderName;
    }
}
