package com.nexo_chain.shared.files;

public enum ImageFolder {
    PRODUCTS("products"),
    LOTS("lots");

    private final String folderName;

    ImageFolder(String folderName) {
        this.folderName = folderName;
    }

    public String getFolderName() {
        return folderName;
    }
}
