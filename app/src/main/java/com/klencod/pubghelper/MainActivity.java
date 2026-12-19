package com.klencod.pubghelper;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

public class MainActivity extends Activity {

    private static final int BG = 0xFF0F1419;
    private static final int CARD = 0xFF1B2430;
    private static final int ACC = 0xFFF5A623;
    private static final int TXT = 0xFFFFFFFF;
    private static final int SUB = 0xFFB0BAC5;

    private static final String[] S_NAMES = {"مبتدئ (تحكم أكثر)", "متوازن (الأنسب للبداية)", "سريع (لمن تعوّد)"};
    private static final String[] CAM_LABELS = {"TPP (الشخصية، المركبة)", "الكاميرا (الهبوط بالمظلة)", "FPP (الشخصية)"};
    private static final int[][] CAM = {
            {100, 100, 90},
            {120, 120, 100},
            {140, 140, 120}
    };
    private static final String[] SCOPE_LABELS = {
            "مصوّب: نقطة استهداف حمراء، ثلاثي الأبعاد، حديدي، مائل",
            "منظار ×2", "منظار ×3", "منظار ×4", "منظار ×6", "منظار ×8"
    };
    private static final int[][] SCOPE = {
            {45, 38, 32, 26, 18, 10},
            {50, 42, 35, 28, 20, 12},
            {58, 48, 40, 32, 24, 14}
    };

    private static final String[] T_NAMES = {"جوالك LT M50s (مقترح)", "جوال ضعيف", "جوال متوسط", "جوال قوي"};
    private static final String[] GFX = {
            "• الرسوميات: متوازن (وإذا تقطّع ارجع إلى سلس)\n• معدل الإطارات: عالٍ، وجرّب فائق إن كان متاحاً\n• الظلال: مغلقة في البداية\n• مضاد التعرج: مغلق\n\nجرّب 3 مباريات، فإذا ثبتت اللعبة وبقي الجوال بارداً ارفع درجة واحدة فقط.",
            "• الرسوميات: سلس (Smooth)\n• معدل الإطارات: منخفض أو متوسط، المهم الثبات\n• الظلال: مغلقة\n• مضاد التعرج: مغلق",
            "• الرسوميات: سلس أو متوازن\n• معدل الإطارات: عالٍ، وارجع للمتوسط لو حصل تقطيع\n• الظلال: مغلقة (شغّلها إن بقي الجهاز ثابتاً)\n• مضاد التعرج: مغلق",
            "• الرسوميات: متوازن أو HD\n• معدل الإطارات: أعلى خيار متاح (60 أو 90)\n• الظلال: مفعّلة، فهي تكشف لك الأعداء\n• مضاد التعرج: مفعّل"
    };

    private static final String[] D_NAMES = {
            "التحكم بارتداد السلاح في ساحة التدريب",
            "التصويب على أهداف متحركة",
            "تبديل الأسلحة والتعبئة بسرعة",
            "الحركة والتنقل بين الأغطية"
    };
    private static final int[] D_MIN = {5, 5, 3, 3};

    private static final String[] F_NAMES = {"3 أصابع (للبداية)", "4 أصابع (لما تتعود)"};
    private static final String[] B_NAMES3 = {"حركة", "نار", "نار", "سكوب", "قفز", "انحناء", "انبطاح", "تعبئة"};
    private static final float[][] B_POS3 = {
            {0.14f, 0.68f, 0.13f}, {0.10f, 0.36f, 0.07f}, {0.90f, 0.52f, 0.09f}, {0.74f, 0.40f, 0.06f},
            {0.90f, 0.82f, 0.065f}, {0.77f, 0.76f, 0.055f}, {0.66f, 0.84f, 0.055f}, {0.60f, 0.62f, 0.055f}
    };
    private static final String[] B_NAMES4 = {"حركة", "نار", "نار", "سكوب", "قفز", "انحناء", "انبطاح", "تعبئة", "ميل", "ميل"};
    private static final float[][] B_POS4 = {
            {0.14f, 0.68f, 0.13f}, {0.10f, 0.40f, 0.07f}, {0.90f, 0.52f, 0.09f}, {0.74f, 0.40f, 0.06f},
            {0.90f, 0.82f, 0.065f}, {0.77f, 0.76f, 0.055f}, {0.66f, 0.84f, 0.055f}, {0.60f, 0.62f, 0.055f},
            {0.22f, 0.20f, 0.05f}, {0.88f, 0.20f, 0.05f}
    };

    private static final String[] W_NAMES = {"مواجهات قريبة", "متوازن (الأنسب للمبتدئ)", "بعيد (قنص)"};
    private static final String[] W_TXT = {
            "• Micro Uzi: سرعة إطلاق عالية، ممتاز داخل الغرف والمواجهات القريبة.\n• S12K أو S686 (شوتقن): ضربة أو ضربتان في المسافات القصيرة جداً، لكنها تحتاج دقة.\n• Groza: ضربتا رأس إلى ثلاث تكفي غالباً لإسقاط العدو.\n• M762: قوة كبيرة وارتداد أعلى، لمن تدرّب عليه.",
            "• M416: ثابت وسهل التحكم، وهو أفضل بداية.\n• Micro Uzi: للغرف والمواجهات القريبة.\n• Kar98: طلقة رأس واحدة تقتل غالباً.\n• S12K: للاقتحامات القريبة جداً.",
            "• M24: طلقة رأس واحدة تقتل غالباً حتى مع الخوذة، وتناسب الوقوف فوق حاوية عالية.\n• Kar98: بديل أخف، وطلقة الرأس تقتل غالباً.\n• M416: لتحمي نفسك إذا اقترب منك العدو.\n• Micro Uzi: للمواجهات القريبة المفاجئة."
    };
    private int wsel = 1;

    private LinearLayout content;
    private SharedPreferences sp;
    private CountDownTimer timer;
    private TextView timerView;
    private boolean onHome = true;
    private int style = 1;
    private int tier = 0;
    private int fingers = 0;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("pubg_helper", MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(BG);
        sv.setFillViewport(true);
        sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        content.setPadding(p, dp(32), p, p);
        sv.addView(content);
        setContentView(sv);
        showHome();
    }

    @Override
    public void onBackPressed() {
        if (onHome) {
            super.onBackPressed();
        } else {
            showHome();
        }
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }

    // ---------- helpers ----------

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams lp() {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        l.setMargins(0, dp(6), 0, dp(6));
        return l;
    }

    private TextView tv(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        t.setPadding(0, dp(6), 0, dp(6));
        return t;
    }

    private TextView card(String s) {
        TextView t = tv(s, 15, TXT, false);
        t.setBackgroundColor(CARD);
        t.setPadding(dp(12), dp(12), dp(12), dp(12));
        t.setLineSpacing(0, 1.2f);
        t.setLayoutParams(lp());
        return t;
    }

    private Button btn(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(0xFF000000);
        b.setBackgroundColor(ACC);
        b.setOnClickListener(l);
        b.setLayoutParams(lp());
        return b;
    }

    private LinearLayout choices(String[] names, int sel, IntConsumer cb) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < names.length; i++) {
            final int k = i;
            Button b = new Button(this);
            b.setText(names[i]);
            b.setAllCaps(false);
            b.setTextColor(i == sel ? 0xFF000000 : TXT);
            b.setBackgroundColor(i == sel ? ACC : CARD);
            b.setOnClickListener(x -> cb.accept(k));
            b.setLayoutParams(lp());
            r.addView(b);
        }
        return r;
    }

    private void reset(String title, boolean home) {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        content.removeAllViews();
        onHome = home;
        if (!home) {
            content.addView(btn("← رجوع", x -> showHome()));
        }
        content.addView(tv(title, 24, ACC, true));
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private int todayCount() {
        return sp.getInt("d_" + today(), 0);
    }

    // ---------- screens ----------

    private void showHome() {
        reset("مساعد ببجي 🎯", true);
        content.addView(card("جاهز للكلاتش؟\nمضبوط على جوال LT M50s (رام 8GB، معالج MediaTek)\nتدريبات اليوم: " + todayCount()));
        content.addView(btn("🎚 الحساسية", x -> showSens()));
        content.addView(btn("🌀 الجيروسكوب", x -> showGyro()));
        content.addView(btn("🖥 إعدادات الرسوميات", x -> showGfx()));
        content.addView(btn("🎮 وضع اللعب", x -> showGame()));
        content.addView(btn("⏱ التدريب اليومي", x -> showTrain()));
        content.addView(btn("🔫 أسلحة المستودع", x -> showWarehouse()));
        content.addView(btn("🕹 تخطيط الأزرار", x -> showLayout()));
        content.addView(btn("🏆 دليل الكلاتش", x -> showClutch()));
        content.addView(card("التطبيق لا يطلب حسابك ولا يعدّل ملفات اللعبة. أنت تضبط الإعدادات بنفسك داخل اللعبة، وهذا يحمي حسابك من الحظر."));
    }

    private void showSens() {
        reset("الحساسية", false);
        content.addView(card("المسار في اللعبة:\nالإعدادات ← الحساسية ← الإعدادات الأساسية"));
        content.addView(tv("اختر أسلوبك:", 16, SUB, false));
        content.addView(choices(S_NAMES, style, i -> {
            style = i;
            showSens();
        }));
        final int[] c = CAM[style];
        final int[] s = SCOPE[style];
        StringBuilder sb = new StringBuilder("حساسية الكاميرا (نظرة حرة)\n");
        for (int i = 0; i < c.length; i++) {
            sb.append("• ").append(CAM_LABELS[i]).append(": ").append(c[i]).append("%\n");
        }
        sb.append("\nحساسية التصويب بالمنظار\n");
        for (int i = 0; i < s.length; i++) {
            sb.append("• ").append(SCOPE_LABELS[i]).append(": ").append(s[i]).append("%\n");
        }
        final String all = sb.toString().trim();
        content.addView(card(all));
        content.addView(btn("نسخ الأرقام", x -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("sens", all));
            Toast.makeText(this, "تم النسخ", Toast.LENGTH_SHORT).show();
        }));
        content.addView(card("كيف تضبطها:\n1) افتح الإعدادات ثم الحساسية، وابقَ في تبويب «الإعدادات الأساسية».\n2) ضع أرقام «حساسية الكاميرا (نظرة حرة)»، ثم انزل لأرقام التصويب بالمنظار (ستجد ×6 و×8 في الأسفل).\n3) اضغط «تعديل ساحات التدريب» في أعلى الصفحة وجرّب 10 دقائق.\n4) إذا كان التصويب سريعاً قلّل 5 إلى 10، وإذا كان بطيئاً زِد 5 إلى 10.\n\nتبويب «الإعدادات المتقدمة» فيه حساسية الجيروسكوب وإعدادات مخصصة لكل نوع سلاح (AR وSMG وغيرها)."));
        content.addView(card("قيمك الحالية في اللعبة (من صورك):\n• الكاميرا: TPP 140%، المظلة 140%، FPP 120%\n• منظار ×6: 15%، ومنظار ×8: 12%\nالكاميرا عندك قريبة من أسلوب «سريع»."));
        content.addView(btn("🌀 الجيروسكوب", x -> showGyro()));
    }

    private void showGyro() {
        reset("الجيروسكوب", false);
        content.addView(card("حالة الجيروسكوب عندك (من صورك):\n• جيروسكوب: «تشغيل دائمًا» ✅ مفعّل\n• عكس الجيروسكوب: إيقاف\n• تصويب العبوات المتفجرة بالجيروسكوب: تشغيل\n• حساسية الجيروسكوب ADS: تشغيل"));
        content.addView(card("حساسية الجيروسكوب الحالية (الحساسية ← الإعدادات المتقدمة):\n• بدون منظار TPP: 302%\n• بدون منظار FPP: 278%\n• تصويب منظور الشخص الثالث: 200%\n• تصويب منظور الشخص الأول: 199%"));
        content.addView(card("أين تجده في اللعبة:\nالإعدادات ← عناصر التحكم ← إعدادات إطلاق النار ← جيروسكوب، وفيه ثلاثة خيارات: إيقاف، تشغيل المنظار، تشغيل دائمًا."));
        content.addView(card("أي خيار تختار؟\n• إيقاف: للمبتدئ حتى تثبت يده على اللمس.\n• تشغيل المنظار: يعمل الجيروسكوب عند التصويب بالمنظار فقط، وهو أسهل للتحكم بالارتداد.\n• تشغيل دائمًا: يتحرك التصويب مع ميلان الجوال في كل وقت، ويناسب من تعوّد عليه.\n\nإذا اهتز تصويبك أو تحرك بدون قصد، جرّب «تشغيل المنظار» أو قلّل القيم 20 إلى 30، وجرّبها في ساحة التدريب."));
    }

    private void showWarehouse() {
        reset("أسلحة المستودع", false);
        content.addView(card("هذا للمستودع (حرب الفرق TDM). الأسلحة المتاحة تفتح بحسب مستواك، فاختر من القائمة ما هو مفتوح عندك."));
        content.addView(tv("اختر أسلوبك:", 16, SUB, false));
        content.addView(choices(W_NAMES, wsel, i -> {
            wsel = i;
            showWarehouse();
        }));
        content.addView(card(W_TXT[wsel]));
        content.addView(card("كيف تقتل بضربة أو ضربتين:\n• صوّب على الرأس دائماً، فهو أسرع طريق للقتل.\n• القناصة (M24 وKar98): لا تتحرك بعد الطلقة، واختبئ خلف الغطاء وبدّل الزاوية.\n• الشوتقن: اقترب من الباب أو الزاوية، ولا تصوّب من بعيد.\n• لا تكرر الظهور من نفس المكان، فالعدو يتوقعك.\n• خذ سلاحاً قريباً وآخر بعيداً حتى تغطي كل المسافات."));
        content.addView(card("تنبيه: هذه الأسلحة هي الأكثر ذكراً في أدلة المستودع، لكن اللعبة تتغيّر مع التحديثات وتختلف الأسلحة المفتوحة من لاعب لآخر. جرّب في المباريات وغيّر التشكيلة حسب ما يناسبك."));
    }

    private void showGfx() {
        reset("الرسومات الجرافيكية", false);
        content.addView(card("المسار في اللعبة:\nالإعدادات ← الرسومات الجرافيكية"));
        content.addView(tv("اختر قوة جوالك:", 16, SUB, false));
        content.addView(choices(T_NAMES, tier, i -> {
            tier = i;
            showGfx();
        }));
        content.addView(card(GFX[tier]));
        content.addView(card("أسماء الخيارات قد تختلف قليلاً حسب إصدار اللعبة.\n\nلثبات أفضل:\n• أغلق التطبيقات المفتوحة في الخلفية\n• اترك مساحة فارغة في الذاكرة\n• أوقف وضع توفير الطاقة\n• لا تلعب والجوال يشحن وهو ساخن"));
    }

    private void showGame() {
        reset("وضع اللعب", false);
        content.addView(card("«عدم الإزعاج» يوقف المكالمات والإشعارات أثناء المباراة، فلا يقطع عليك أحد الكلاتش."));
        content.addView(btn("تفعيل عدم الإزعاج", x -> setDnd(true)));
        content.addView(btn("إيقاف عدم الإزعاج", x -> setDnd(false)));
        content.addView(tv("ألعاب ببجي المثبتة على جوالك:", 16, SUB, false));

        PackageManager pm = getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> list = pm.queryIntentActivities(i, 0);
        int found = 0;
        for (ResolveInfo ri : list) {
            String label = ri.loadLabel(pm).toString();
            if (label.toUpperCase(Locale.ROOT).contains("PUBG")) {
                final String pkg = ri.activityInfo.packageName;
                found++;
                content.addView(btn("تشغيل: " + label, x -> {
                    Intent li = getPackageManager().getLaunchIntentForPackage(pkg);
                    if (li != null) startActivity(li);
                }));
            }
        }
        if (found == 0) {
            content.addView(card("لم أجد لعبة ببجي على الجوال."));
        }
    }

    private void setDnd(boolean on) {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (!nm.isNotificationPolicyAccessGranted()) {
            Toast.makeText(this, "فعّل إذن التطبيق ثم ارجع", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
            return;
        }
        nm.setInterruptionFilter(on
                ? NotificationManager.INTERRUPTION_FILTER_ALARMS
                : NotificationManager.INTERRUPTION_FILTER_ALL);
        Toast.makeText(this, on ? "تم تفعيل عدم الإزعاج" : "تم الإيقاف", Toast.LENGTH_SHORT).show();
    }

    private void showTrain() {
        reset("التدريب اليومي", false);
        timerView = tv("اختر تمريناً وابدأ المؤقت", 18, TXT, true);
        content.addView(timerView);
        content.addView(card("تدريبات اليوم: " + todayCount() + "\nإجمالي التدريبات: " + sp.getInt("total", 0)));
        for (int i = 0; i < D_NAMES.length; i++) {
            final int k = i;
            content.addView(card(D_NAMES[i] + "\nالمدة: " + D_MIN[i] + " دقائق"));
            content.addView(btn("ابدأ", x -> startDrill(k)));
        }
    }

    private void startDrill(final int k) {
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(D_MIN[k] * 60000L, 1000) {
            @Override
            public void onTick(long ms) {
                long s = ms / 1000;
                timerView.setText(String.format(Locale.US, "%s  %02d:%02d", D_NAMES[k], s / 60, s % 60));
            }

            @Override
            public void onFinish() {
                String key = "d_" + today();
                sp.edit().putInt(key, sp.getInt(key, 0) + 1)
                        .putInt("total", sp.getInt("total", 0) + 1).apply();
                timerView.setText("انتهى التمرين ✅");
                Toast.makeText(MainActivity.this, "أحسنت!", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void showClutch() {
        reset("دليل الكلاتش", false);
        content.addView(card("1) اسمع قبل ما تتحرك\nالسماعات تعطيك اتجاه الأقدام والطلقات. لا تطلع للمكشوف قبل ما تعرف أين العدو.\n\n2) اختر غطاءً ثابتاً\nجدار أو صخرة أو بيت بمدخل واحد. لا تجرِ في الأرض المفتوحة.\n\n3) الدخان قبل التقدم\nارمِ دخاناً قبل إنعاش زميلك أو التقدم، فهو يقطع نظر العدو عنك.\n\n4) عدو واحد في كل مرة\nركّز على الأقرب، وإذا نزلت صحتك ارجع للغطاء وعالج.\n\n5) جهّز نفسك\nحافظ على الضمادات والمسكنات، وبدّل الذخيرة قبل أن تفرغ.\n\n6) اهدأ\nأغلب الخسارات تأتي من التسرّع. اللاعب الهادئ يكسب أغلب المواجهات الأخيرة."));
        content.addView(card("تمرين مفيد: قبل كل مباراة جرّب دقيقتين في ساحة التدريب على الارتداد."));
    }

    private void showLayout() {
        reset("تخطيط الأزرار", false);
        content.addView(tv("اختر عدد الأصابع:", 16, SUB, false));
        content.addView(choices(F_NAMES, fingers, i -> {
            fingers = i;
            showLayout();
        }));
        LayoutView lv = new LayoutView(this,
                fingers == 0 ? B_NAMES3 : B_NAMES4,
                fingers == 0 ? B_POS3 : B_POS4);
        lv.setLayoutParams(lp());
        content.addView(lv);
        if (fingers == 0) {
            content.addView(card("• الإبهام الأيسر: عصا الحركة.\n• الإبهام الأيمن: الكاميرا والتصويب، ويصل لأزرار القفز والانحناء والانبطاح.\n• السبابة: زر النار (اليمين أو اليسار حسب راحتك).\n• زر السكوب قرب النار اليمين، فتفتح السكوب وتطلق بسرعة."));
        } else {
            content.addView(card("• الإبهامان: الحركة والكاميرا فقط.\n• السبابتان: زرا النار وزرا الميل يمين ويسار، فتطلّ من خلف الغطاء وتطلق بدون أن تتوقف.\n• هذا الأسلوب أسرع في الكلاتش، لكنه يحتاج تدريباً، فابدأ بـ 3 أصابع."));
        }
        content.addView(card("كيف تطبّقه:\n1) من الإعدادات افتح «عناصر التحكم» وابحث عن «تخصيص التخطيط».\n2) اختر نفس عدد الأصابع.\n3) اسحب كل زر إلى مكانه في الرسم، وكبّر زر النار قليلاً.\n4) اضغط «حفظ» (و«إعادة التعيين» ترجعه كما كان)، ثم جرّبه في ساحة التدريب.\n\nالأماكن تقريبية، فعدّلها حسب حجم يدك وجوالك."));
    }

    private class LayoutView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String[] names;
        private final float[][] pos;

        LayoutView(Context c, String[] names, float[][] pos) {
            super(c);
            this.names = names;
            this.pos = pos;
        }

        @Override
        protected void onMeasure(int wSpec, int hSpec) {
            int width = View.MeasureSpec.getSize(wSpec);
            setMeasuredDimension(width, width / 2);
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth();
            float h = getHeight();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(CARD);
            c.drawRoundRect(new RectF(0, 0, w, h), dp(12), dp(12), paint);
            for (int i = 0; i < names.length; i++) {
                float cx = pos[i][0] * w;
                float cy = pos[i][1] * h;
                float r = pos[i][2] * w;
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0x33F5A623);
                c.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dp(2));
                paint.setColor(ACC);
                c.drawCircle(cx, cy, r, paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(TXT);
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTextSize(w * 0.03f);
                c.drawText(names[i], cx, cy + paint.getTextSize() / 3f, paint);
            }
        }
    }
}