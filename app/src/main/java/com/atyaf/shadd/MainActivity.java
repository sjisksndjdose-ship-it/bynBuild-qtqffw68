package com.atyaf.shadd;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String[] MAIN_MENU = {
            "لم يعجبني",
            "إساءة للأطفال",
            "عنف",
            "سلع وخدمات غير قانونية",
            "محتوى للكبار غير قانوني",
            "معلومات خاصة",
            "نصب أو احتيال",
            "حقوق النشر",
            "إزعاج",
            "أخرى",
            "ليس مخالفاً، ولكن يجب إزالته"
    };

    private static final String[] CHILD_ABUSE_SUB = {
            "إساءة جنسية لأطفال",
            "اعتداء جنسي على الأطفال"
    };

    private static final String[] VIOLENCE_SUB = {
            "إهانات أو معلومات مضللة",
            "رسومات أو محتوى مشبوه",
            "عنف شديد، تشريح",
            "خطاب أو رموز كراهية",
            "دعوة للعنف",
            "جريمة منظمة",
            "إرهاب",
            "إساءة لحيوان"
    };

    private static final String[] ILLEGAL_GOODS_SUB = {
            "أسلحة", "مخدرات", "وثائق مزيفة", "مال مزيف",
            "أدوات وبرامج اختراق", "بضائع مزيفة", "سلع وخدمات أخرى"
    };

    private static final String[] ADULT_ILLEGAL_SUB = {
            "إساءة للأطفال", "خدمات جنسية غير مصرّح بها", "إساءة لحيوان",
            "صور جنسية دون موافقة", "إباحية", "محتوى جنسي غير قانوني آخر"
    };

    private static final String[] PRIVATE_INFO_SUB = {
            "صور خاصة", "رقم الهاتف", "العنوان", "وثائق أو بيانات مسروقة", "معلومات شخصية أخرى"
    };

    private static final String[] SCAM_SUB = {
            "انتحال شخصية", "مطالبات مالية خادعة أو غير واقعية",
            "برامج ضارة أو تصيّد", "بائع أو منتج أو خدمة احتيالية"
    };

    private static final String[] SPAM_SUB = {
            "إهانات أو معلومات مضللة", "ترويج لمحتوى غير قانوني", "الترويج لمحتوى آخر"
    };

    private static final String[] OTHER_SUB = {
            "لم يعجبني", "معلومات مزيفة أو تشهير", "محتوى للكبار غير قانوني",
            "سلع وخدمات غير قانونية", "شيء آخر"
    };

    private LocalStore store;
    private View pageSend, pageLogs, pageSettings;
    private Button navSend, navLogs, navSettings;
    private TextView tvSummaryStats, tvStatus, tvLogsContent, tvAccountsList;
    private EditText etPhoneNumber, etAccountLabel, etOtpCode, etPassword2FA, etSessionString;

    private String pendingPhoneCodeHash = "";
    private int pendingDcId = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new LocalStore(this);

        pageSend = findViewById(R.id.pageSend);
        pageLogs = findViewById(R.id.pageLogs);
        pageSettings = findViewById(R.id.pageSettings);

        navSend = findViewById(R.id.navSend);
        navLogs = findViewById(R.id.navLogs);
        navSettings = findViewById(R.id.navSettings);

        tvSummaryStats = findViewById(R.id.tvSummaryStats);
        tvStatus = findViewById(R.id.tvStatus);
        tvLogsContent = findViewById(R.id.tvLogsContent);
        tvAccountsList = findViewById(R.id.tvAccountsList);

        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etAccountLabel = findViewById(R.id.etAccountLabel);
        etOtpCode = findViewById(R.id.etOtpCode);
        etPassword2FA = findViewById(R.id.etPassword2FA);
        etSessionString = findViewById(R.id.etSessionString);

        navSend.setOnClickListener(v -> switchTab(0));
        navLogs.setOnClickListener(v -> switchTab(1));
        navSettings.setOnClickListener(v -> switchTab(2));

        findViewById(R.id.btnViolationType).setOnClickListener(v -> showMainViolationMenu());
        findViewById(R.id.btnAddLinks).setOnClickListener(v -> showInputDialog("إضافة روابط", "أدخل الروابط أو اليوزر", store.getLinks(), val -> {
            store.setLinks(val);
            tvStatus.setText("تم حفظ الروابط.");
        }));
        findViewById(R.id.btnReason).setOnClickListener(v -> showInputDialog("الكليشة (اختياري)", "اكتب سبب أو كليشة البلاغ", store.getReason(), val -> {
            store.setReason(val);
            tvStatus.setText("تم تحديث الكليشة.");
        }));
        findViewById(R.id.btnCount).setOnClickListener(v -> showInputDialog("عدد البلاغات (اختياري)", "أدخل العدد المطلوب", store.getCount(), val -> {
            store.setCount(val);
            tvStatus.setText("تم تحديد العدد: " + val);
        }));
        findViewById(R.id.btnDelay).setOnClickListener(v -> showInputDialog("التأخير (اختياري)", "أدخل التأخير بالثواني", store.getDelay(), val -> {
            store.setDelay(val);
            tvStatus.setText("تم تحديد التأخير: " + val);
        }));
        findViewById(R.id.btnInfo).setOnClickListener(v -> showInfoDialog());
        findViewById(R.id.btnClearInfo).setOnClickListener(v -> {
            store.setViolation("");
            store.setReason("");
            store.setCount("");
            store.setDelay("");
            tvStatus.setText("تم حذف المعلومات.");
            Toast.makeText(this, "تم حذف المعلومات", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnClearLinks).setOnClickListener(v -> {
            store.setLinks("");
            tvStatus.setText("تم حذف الروابط.");
            Toast.makeText(this, "تم حذف الروابط", Toast.LENGTH_SHORT).show();
        });
        findViewById(R.id.btnStartReport).setOnClickListener(v -> startReport());
        findViewById(R.id.btnJoinChat).setOnClickListener(v -> showInputDialog("انضمام لمحادثة خاصة", "أدخل رابط الدعوة", "", val -> {
            if (!val.trim().isEmpty()) openUrl(val.trim());
        }));
        findViewById(R.id.btnDeveloper).setOnClickListener(v -> showDeveloperDialog());
        findViewById(R.id.btnMyAccounts).setOnClickListener(v -> switchTab(2));

        findViewById(R.id.btnClearLogs).setOnClickListener(v -> {
            store.clearLogs();
            refreshViews();
        });

        // Real account session actions
        findViewById(R.id.btnSendCode).setOnClickListener(v -> {
            String phone = etPhoneNumber.getText().toString().trim();
            TelegramBridge.requestLoginCode(phone, (ok, hash, dc, msg) -> runOnUiThread(() -> {
                if (ok) {
                    pendingPhoneCodeHash = hash;
                    pendingDcId = dc;
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                tvStatus.setText(msg);
            }));
        });

        findViewById(R.id.btnVerifySession).setOnClickListener(v -> {
            String phone = etPhoneNumber.getText().toString().trim();
            String label = etAccountLabel.getText().toString().trim();
            String code = etOtpCode.getText().toString().trim();
            String pass = etPassword2FA.getText().toString().trim();
            TelegramBridge.verifyAndCreateSession(phone, label, pendingPhoneCodeHash, code, pass, pendingDcId, (ok, session, msg) -> runOnUiThread(() -> {
                if (ok && session != null) {
                    store.upsertSession(session);
                    etOtpCode.setText("");
                    etPassword2FA.setText("");
                    refreshViews();
                }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                tvStatus.setText(msg);
            }));
        });

        findViewById(R.id.btnImportSession).setOnClickListener(v -> {
            String phone = etPhoneNumber.getText().toString().trim();
            String label = etAccountLabel.getText().toString().trim();
            String sessionStr = etSessionString.getText().toString().trim();
            if (sessionStr.isEmpty()) {
                Toast.makeText(this, "الصق String Session أولاً", Toast.LENGTH_SHORT).show();
                return;
            }
            LocalStore.TelegramSession s = TelegramBridge.importSessionString(phone, label, sessionStr, pendingDcId);
            store.upsertSession(s);
            etSessionString.setText("");
            refreshViews();
            Toast.makeText(this, "تم استيراد وحفظ الجلسة", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnRemoveLastSession).setOnClickListener(v -> {
            List<LocalStore.TelegramSession> list = store.getSessions();
            if (list.isEmpty()) {
                Toast.makeText(this, "لا توجد جلسات لحذفها", Toast.LENGTH_SHORT).show();
                return;
            }
            LocalStore.TelegramSession last = list.get(list.size() - 1);
            store.removeSessionByPhone(last.phone);
            refreshViews();
            Toast.makeText(this, "تم حذف الحساب: " + last.phone, Toast.LENGTH_SHORT).show();
        });

        refreshViews();
    }

    private void switchTab(int index) {
        pageSend.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        pageLogs.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        pageSettings.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        int active = ContextCompat.getColor(this, R.color.btn_blue);
        int inactive = 0xFF232334;
        int white = ContextCompat.getColor(this, R.color.text_primary);
        int muted = ContextCompat.getColor(this, R.color.text_muted);

        navSend.setBackgroundTintList(ColorStateList.valueOf(index == 0 ? active : inactive));
        navSend.setTextColor(index == 0 ? white : muted);

        navLogs.setBackgroundTintList(ColorStateList.valueOf(index == 1 ? active : inactive));
        navLogs.setTextColor(index == 1 ? white : muted);

        navSettings.setBackgroundTintList(ColorStateList.valueOf(index == 2 ? active : inactive));
        navSettings.setTextColor(index == 2 ? white : muted);

        refreshViews();
    }

    private void refreshViews() {
        tvSummaryStats.setText("عدد حساباتك: " + store.getAccountsCount() + "  |  عدد البلاغات: " + store.getTotalReports());
        String logs = store.getLogs();
        tvLogsContent.setText(logs.isEmpty() ? "لا توجد بلاغات مسجلة بعد." : logs);
        String accs = store.getAccountsSummary();
        tvAccountsList.setText(accs.isEmpty() ? "لا توجد جلسات حسابات محفوظة بعد." : accs);
    }

    private void showMainViolationMenu() {
        new AlertDialog.Builder(this)
                .setTitle("نوع المخالفة")
                .setItems(MAIN_MENU, (d, which) -> {
                    switch (which) {
                        case 0:
                            store.setViolation("لم يعجبني");
                            store.setReason("");
                            tvStatus.setText("المخالفة: لم يعجبني (مباشر بدون سبب)");
                            startReport();
                            break;
                        case 1: showSub("إساءة للأطفال", CHILD_ABUSE_SUB, "إساءة للأطفال", false); break;
                        case 2: showSub("عنف", VIOLENCE_SUB, "عنف", false); break;
                        case 3: showSub("سلع وخدمات غير قانونية", ILLEGAL_GOODS_SUB, "سلع وخدمات غير قانونية", false); break;
                        case 4: showAdultSub("محتوى للكبار غير قانوني"); break;
                        case 5: showSub("معلومات خاصة", PRIVATE_INFO_SUB, "معلومات خاصة", false); break;
                        case 6: showSub("نصب أو احتيال", SCAM_SUB, "نصب أو احتيال", false); break;
                        case 7:
                            store.setViolation("حقوق النشر");
                            tvStatus.setText("المخالفة: حقوق النشر");
                            promptOptionalReason();
                            break;
                        case 8: showSub("إزعاج", SPAM_SUB, "إزعاج", false); break;
                        case 9: showOtherSub("أخرى"); break;
                        case 10:
                            store.setViolation("ليس مخالفاً، ولكن يجب إزالته");
                            store.setReason("");
                            tvStatus.setText("المخالفة: ليس مخالفاً، ولكن يجب إزالته (مباشر)");
                            startReport();
                            break;
                    }
                })
                .show();
    }

    private void showSub(String title, String[] options, String prefix, boolean direct) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(options, (d, which) -> {
                    String path = prefix + " > " + options[which];
                    store.setViolation(path);
                    tvStatus.setText("المخالفة: " + path);
                    if (direct) startReport(); else promptOptionalReason();
                })
                .show();
    }

    private void showAdultSub(String prefix) {
        new AlertDialog.Builder(this)
                .setTitle(prefix)
                .setItems(ADULT_ILLEGAL_SUB, (d, which) -> {
                    if (which == 0) {
                        new AlertDialog.Builder(this)
                                .setTitle("إساءة للأطفال")
                                .setItems(CHILD_ABUSE_SUB, (d2, w2) -> {
                                    String path = prefix + " > إساءة للأطفال > " + CHILD_ABUSE_SUB[w2];
                                    store.setViolation(path);
                                    tvStatus.setText("المخالفة: " + path);
                                    promptOptionalReason();
                                })
                                .show();
                    } else {
                        String path = prefix + " > " + ADULT_ILLEGAL_SUB[which];
                        store.setViolation(path);
                        tvStatus.setText("المخالفة: " + path);
                        promptOptionalReason();
                    }
                })
                .show();
    }

    private void showOtherSub(String prefix) {
        new AlertDialog.Builder(this)
                .setTitle(prefix)
                .setItems(OTHER_SUB, (d, which) -> {
                    String path = prefix + " > " + OTHER_SUB[which];
                    store.setViolation(path);
                    tvStatus.setText("المخالفة: " + path);
                    if (which == 4) {
                        store.setReason("");
                        startReport();
                    } else {
                        promptOptionalReason();
                    }
                })
                .show();
    }

    private void promptOptionalReason() {
        showInputDialog("سبب أو كليشة البلاغ (اختياري)", "اتركه فارغاً أو اكتب السبب", store.getReason(), val -> {
            store.setReason(val);
            tvStatus.setText("المخالفة: " + store.getViolation());
        });
    }

    private void showInfoDialog() {
        String info = "الجلسات المحفوظة: " + store.getAccountsCount()
                + "\nالروابط: " + (store.getLinks().isEmpty() ? "غير محدد" : store.getLinks())
                + "\nنوع المخالفة: " + (store.getViolation().isEmpty() ? "غير محدد" : store.getViolation())
                + "\nالكليشة: " + (store.getReason().isEmpty() ? "بدون" : store.getReason())
                + "\nعدد البلاغات: " + (store.getCount().isEmpty() ? "1" : store.getCount())
                + "\nالتأخير: " + (store.getDelay().isEmpty() ? "0" : store.getDelay());
        new AlertDialog.Builder(this)
                .setTitle("المعلومات الحالية")
                .setMessage(info)
                .setPositiveButton("إغلاق", null)
                .show();
    }

    private void showDeveloperDialog() {
        String[] devs = {"حساب المطور (@yokairos)", "حساب المطور (@nq6q6)"};
        new AlertDialog.Builder(this)
                .setTitle("التواصل مع المطور")
                .setItems(devs, (d, which) -> openUrl(which == 0 ? LocalStore.DEV_1_URL : LocalStore.DEV_2_URL))
                .show();
    }

    private void startReport() {
        String links = store.getLinks();
        String violation = store.getViolation();
        if (links.isEmpty()) {
            Toast.makeText(this, "أضف الروابط أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        if (violation.isEmpty()) {
            Toast.makeText(this, "اختر نوع المخالفة أولاً", Toast.LENGTH_SHORT).show();
            return;
        }
        List<LocalStore.TelegramSession> sessions = store.getSessions();
        if (sessions.isEmpty()) {
            Toast.makeText(this, "أضف جلسة حساب من الإعدادات أولاً", Toast.LENGTH_SHORT).show();
            switchTab(2);
            return;
        }

        int count = 1;
        try {
            if (!store.getCount().isEmpty()) count = Math.max(1, Integer.parseInt(store.getCount().trim()));
        } catch (NumberFormatException ignored) {}

        int delay = 0;
        try {
            if (!store.getDelay().isEmpty()) delay = Math.max(0, Integer.parseInt(store.getDelay().trim()));
        } catch (NumberFormatException ignored) {}

        tvStatus.setText("جاري إرسال البلاغات عبر " + sessions.size() + " جلسة...");
        TelegramBridge.dispatchReports(
                sessions,
                links,
                violation,
                store.getReason(),
                count,
                delay,
                new TelegramBridge.ReportCallback() {
                    @Override
                    public void onProgress(int sent, int total, String message) {
                        runOnUiThread(() -> tvStatus.setText(message + " (" + sent + "/" + total + ")"));
                    }

                    @Override
                    public void onComplete(boolean success, int sentCount, String summary) {
                        runOnUiThread(() -> {
                            String time = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
                            store.addTotalReports(sentCount);
                            store.appendLog("[" + time + "] " + summary + " | " + links);
                            tvStatus.setText(summary);
                            refreshViews();
                            Toast.makeText(MainActivity.this, summary, Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }

    private interface TextCallback { void onSave(String value); }

    private void showInputDialog(String title, String hint, String current, TextCallback cb) {
        final EditText input = new EditText(this);
        input.setHint(hint);
        input.setText(current);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(pad, pad, pad, pad);
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(input)
                .setPositiveButton("حفظ", (d, w) -> cb.onSave(input.getText().toString().trim()))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "تعذر فتح الرابط", Toast.LENGTH_SHORT).show();
        }
    }
}
