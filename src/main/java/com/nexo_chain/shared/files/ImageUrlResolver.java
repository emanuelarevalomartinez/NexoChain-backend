package com.nexo_chain.shared.files;

import java.util.UUID;

public final class ImageUrlResolver {

    private ImageUrlResolver() {
    }

    public static String resolve(ImageFolder folder, UUID entityId, String imageFileName) {
        if (folder == null || entityId == null || imageFileName == null || imageFileName.isBlank()) {
            return null;
        }
        return "/" + folder.getFolderName() + "/" + entityId + "/image";
    }
}
