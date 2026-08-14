package com.example.contactdatabase;

import android.content.Context;

public final class AvatarUtils {
    public static final String[] AVATAR_NAMES = {"avatar_1", "avatar_2", "avatar_3", "avatar_4", "avatar_5"};
    private AvatarUtils() { }

    public static int drawableId(Context context, String avatarName) {
        if (avatarName == null) return R.drawable.ic_default_avatar;
        switch (avatarName) {
            case "avatar_1": return R.drawable.avatar_1;
            case "avatar_2": return R.drawable.avatar_2;
            case "avatar_3": return R.drawable.avatar_3;
            case "avatar_4": return R.drawable.avatar_4;
            case "avatar_5": return R.drawable.avatar_5;
            default: return R.drawable.ic_default_avatar;
        }
    }
}
