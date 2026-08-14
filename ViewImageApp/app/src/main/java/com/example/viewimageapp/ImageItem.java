package com.example.viewimageapp;

public final class ImageItem {
    private final int drawableResId;
    private final String imageUri;
    private final boolean userAdded;

    private ImageItem(int drawableResId, String imageUri, boolean userAdded) {
        this.drawableResId = drawableResId;
        this.imageUri = imageUri;
        this.userAdded = userAdded;
    }

    public static ImageItem fromDrawable(int drawableResId) {
        return new ImageItem(drawableResId, null, false);
    }

    public static ImageItem fromUri(String imageUri) {
        return new ImageItem(0, imageUri, true);
    }

    public int getDrawableResId() { return drawableResId; }
    public String getImageUri() { return imageUri; }
    public boolean isUserAdded() { return userAdded; }
}
