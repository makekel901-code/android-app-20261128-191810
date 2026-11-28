package com.amd.generated.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** AMD Studio signature mark: a tiny tappable circle on top of every screen. */
public class AmdSignatureBadge extends ContentProvider {

    private static final String MARK = "!";
    private static final String SIG_TITLE = "AMD Studio";
    private static final String SIG_BODY = "هذا التطبيق من تصميم وبناء AMD Studio.\nنبني تطبيقات أندرويد بالمحادثة، بتوقيع خاص لكل تطبيق.\n\nللتعديل أو لطلب تطبيق جديد تواصل معنا.";
    private static final String[] SIG_LINK_LABELS = new String[]{};
    private static final String[] SIG_LINK_URLS = new String[]{};
    private static final String TAG = "amd_signature_badge";

    @Override
    public boolean onCreate() {
        Context c = getContext();
        if (c instanceof Application) {
            Application app = (Application) c;
            app.registerActivityLifecycleCallbacks(
                    new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity a, Bundle b) {
                }

                @Override
                public void onActivityStarted(Activity a) {
                }

                @Override
                public void onActivityResumed(Activity a) {
                    attach(a);
                }

                @Override
                public void onActivityPaused(Activity a) {
                }

                @Override
                public void onActivityStopped(Activity a) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity a, Bundle b) {
                }

                @Override
                public void onActivityDestroyed(Activity a) {
                }
            });
        }
        return true;
    }

    private void attach(final Activity a) {
        try {
            View content = a.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) {
                return;
            }
            ViewGroup host = (ViewGroup) content;
            if (host.findViewWithTag(TAG) != null) {
                return;
            }
            TextView badge = new TextView(a);
            badge.setTag(TAG);
            badge.setText(MARK);
            badge.setTextColor(Color.WHITE);
            badge.setTextSize(10f);
            badge.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(Color.parseColor("#1E6BFF"));
            badge.setBackground(bg);
            badge.setContentDescription("توقيع AMD Studio");
            badge.setClickable(true);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    dp(a, 24), dp(a, 24));
            lp.gravity = Gravity.TOP | Gravity.END;
            lp.topMargin = dp(a, 8);
            lp.setMarginEnd(dp(a, 8));
            badge.setLayoutParams(lp);
            badge.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    show(a);
                }
            });
            host.addView(badge);
        } catch (Throwable ignored) {
        }
    }

    private void show(final Context c) {
        try {
            LinearLayout box = new LinearLayout(c);
            box.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(c, 18);
            box.setPadding(pad, pad, pad, pad);
            TextView title = new TextView(c);
            title.setText(SIG_TITLE);
            title.setTextSize(18f);
            title.setTextColor(Color.parseColor("#1E6BFF"));
            box.addView(title);
            TextView body = new TextView(c);
            body.setText(SIG_BODY);
            body.setTextSize(14f);
            body.setPadding(0, dp(c, 10), 0, 0);
            box.addView(body);
            for (int i = 0; i < SIG_LINK_URLS.length; i++) {
                final String linkUrl = SIG_LINK_URLS[i];
                if (linkUrl == null || linkUrl.length() == 0) {
                    continue;
                }
                TextView link = new TextView(c);
                link.setText(SIG_LINK_LABELS[i]);
                link.setTextSize(14f);
                link.setTextColor(Color.parseColor("#1E6BFF"));
                link.setPadding(0, dp(c, 12), 0, 0);
                link.setContentDescription(SIG_LINK_LABELS[i]);
                link.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openLink(c, linkUrl);
                    }
                });
                box.addView(link);
            }
            AlertDialog.Builder b = new AlertDialog.Builder(c);
            b.setView(box);
            b.setPositiveButton("إغلاق", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface d, int w) {
                    d.dismiss();
                }
            });
            b.show();
        } catch (Throwable ignored) {
        }
    }

    private void openLink(Context c, String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(i);
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context c, int value) {
        return (int) (value * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
        return null;
    }

    @Override
    public String getType(Uri u) {
        return null;
    }

    @Override
    public Uri insert(Uri u, ContentValues v) {
        return null;
    }

    @Override
    public int delete(Uri u, String s, String[] a) {
        return 0;
    }

    @Override
    public int update(Uri u, ContentValues v, String s, String[] a) {
        return 0;
    }
}
