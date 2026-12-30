package com.atyaf.shadd;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class LocalStore {
    private static final String PREFS_NAME = "atyaf_shadd_v9_prefs";

    public static final int FIXED_API_ID = 2040;
    public static final String FIXED_API_HASH = "b18441a1ff607e10a989891a5462e627";

    public static final String DEV_1_URL = "https://t.me/yokairos";
    public static final String DEV_2_URL = "https://t.me/nq6q6";

    private final SharedPreferences prefs;

    public LocalStore(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static class TelegramSession {
        public String id;
        public String phone;
        public String label;
        public String sessionString; // MTProto/Client session token or exported string
        public String authKeyHex;
        public int dcId;
        public String username;
        public boolean verified;
        public long addedAt;

        public JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("phone", phone);
            o.put("label", label);
            o.put("sessionString", sessionString);
            o.put("authKeyHex", authKeyHex);
            o.put("dcId", dcId);
            o.put("username", username);
            o.put("verified", verified);
            o.put("addedAt", addedAt);
            return o;
        }

        public static TelegramSession fromJson(JSONObject o) {
            TelegramSession s = new TelegramSession();
            s.id = o.optString("id", "");
            s.phone = o.optString("phone", "");
            s.label = o.optString("label", s.phone);
            s.sessionString = o.optString("sessionString", "");
            s.authKeyHex = o.optString("authKeyHex", "");
            s.dcId = o.optInt("dcId", 2);
            s.username = o.optString("username", "");
            s.verified = o.optBoolean("verified", false);
            s.addedAt = o.optLong("addedAt", 0L);
            return s;
        }
    }

    public String getLinks() { return prefs.getString("links", ""); }
    public void setLinks(String v) { prefs.edit().putString("links", v == null ? "" : v.trim()).apply(); }

    public String getViolation() { return prefs.getString("violation", ""); }
    public void setViolation(String v) { prefs.edit().putString("violation", v == null ? "" : v.trim()).apply(); }

    public String getReason() { return prefs.getString("reason", ""); }
    public void setReason(String v) { prefs.edit().putString("reason", v == null ? "" : v.trim()).apply(); }

    public String getCount() { return prefs.getString("count", ""); }
    public void setCount(String v) { prefs.edit().putString("count", v == null ? "" : v.trim()).apply(); }

    public String getDelay() { return prefs.getString("delay", ""); }
    public void setDelay(String v) { prefs.edit().putString("delay", v == null ? "" : v.trim()).apply(); }

    public int getTotalReports() { return prefs.getInt("total_reports", 0); }
    public void incTotalReports() { prefs.edit().putInt("total_reports", getTotalReports() + 1).apply(); }
    public void addTotalReports(int n) { prefs.edit().putInt("total_reports", getTotalReports() + Math.max(0, n)).apply(); }

    public List<TelegramSession> getSessions() {
        List<TelegramSession> list = new ArrayList<>();
        String raw = prefs.getString("sessions_json", "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                list.add(TelegramSession.fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveSessions(List<TelegramSession> sessions) {
        JSONArray arr = new JSONArray();
        for (TelegramSession s : sessions) {
            try {
                arr.put(s.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString("sessions_json", arr.toString()).apply();
    }

    public void upsertSession(TelegramSession session) {
        List<TelegramSession> list = getSessions();
        boolean replaced = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).phone.equals(session.phone) || list.get(i).id.equals(session.id)) {
                list.set(i, session);
                replaced = true;
                break;
            }
        }
        if (!replaced) {
            list.add(session);
        }
        saveSessions(list);
    }

    public void removeSessionByPhone(String phone) {
        List<TelegramSession> list = getSessions();
        List<TelegramSession> filtered = new ArrayList<>();
        for (TelegramSession s : list) {
            if (!s.phone.equals(phone)) {
                filtered.add(s);
            }
        }
        saveSessions(filtered);
    }

    public int getAccountsCount() {
        return getSessions().size();
    }

    public String getAccountsSummary() {
        List<TelegramSession> list = getSessions();
        if (list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            TelegramSession s = list.get(i);
            if (i > 0) sb.append("\n");
            sb.append(i + 1).append(". ");
            if (s.label != null && !s.label.isEmpty() && !s.label.equals(s.phone)) {
                sb.append(s.label).append(" (").append(s.phone).append(")");
            } else {
                sb.append(s.phone);
            }
            sb.append(" — DC").append(s.dcId);
            sb.append(s.verified ? " [جلسة مفعّلة]" : " [بانتظار التحقق]");
        }
        return sb.toString();
    }

    public String getLogs() { return prefs.getString("logs", ""); }
    public void appendLog(String line) {
        String cur = getLogs();
        String updated = cur.isEmpty() ? line : line + "\n" + cur;
        prefs.edit().putString("logs", updated).apply();
    }
    public void clearLogs() { prefs.edit().putString("logs", "").apply(); }
}
