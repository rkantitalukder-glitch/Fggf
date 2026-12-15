# -*- coding: utf-8 -*-
"""
Instagram Cookie Profile Editor (Chaquopy Module)
Supports explicit user-triggered Cookie validation, fetching profile info & avatar,
removing/deleting profile picture, updating First Name & Username, and Live Check.
No auto-push or background posting logic.
"""

import base64
import json
import re
import requests

WEB_UA = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
)
IG_ANDROID_UA = (
    "Instagram 269.0.0.18.75 Android (33/13; 480dpi; 1080x2400; "
    "samsung; SM-S918B; kalama; en_US; 452938880)"
)


class IG:
    @staticmethod
    def clean_cookie(raw: str) -> str:
        raw = (raw or "").strip().strip('"').strip("'")
        if not raw:
            return ""
        # Preserve all key=value pairs; only trim non-cookie prefix before the first key=value pair
        m = re.search(r"[A-Za-z0-9_.-]+=[^;\s]+", raw)
        if m:
            return raw[m.start():].strip()
        return raw

    @staticmethod
    def extract_sessionid(raw: str) -> str:
        m = re.search(r"sessionid=([^;\s]+)", (raw or "").strip())
        return m.group(1).strip() if m else (raw or "").strip()

    @staticmethod
    def extract_csrf(raw: str) -> str:
        m = re.search(r"csrftoken=([^;\s]+)", (raw or "").strip())
        return m.group(1).strip() if m else "missing"

    @staticmethod
    def extract_uid(sessionid: str) -> str:
        return sessionid.replace("%3A", ":").split(":")[0]

    @staticmethod
    def to_bearer(sessionid: str) -> str:
        uid = IG.extract_uid(sessionid)
        payload = json.dumps({"ds_user_id": uid, "sessionid": sessionid})
        return "Bearer IGT:2:" + base64.b64encode(payload.encode()).decode()

    @staticmethod
    def validate(sid: str) -> bool:
        parts = sid.replace("%3A", ":").split(":")
        return len(parts) >= 3 and parts[0].isdigit()

    @staticmethod
    def _is_default_avatar(url: str) -> bool:
        if not url:
            return True
        lower = url.lower()
        return "44884218_345707102882519" in lower or "default_profile" in lower

    @staticmethod
    def _web_headers(sessionid: str, full_cookie: str) -> dict:
        csrf_token = IG.extract_csrf(full_cookie)
        return {
            "User-Agent": WEB_UA,
            "Accept": "*/*",
            "Accept-Language": "en-US,en;q=0.9",
            "authorization": IG.to_bearer(sessionid),
            "X-CSRFToken": csrf_token,
            "X-IG-App-ID": "936619743392459",
            "X-Requested-With": "XMLHttpRequest",
            "Origin": "https://www.instagram.com",
            "Referer": "https://www.instagram.com/accounts/edit/",
            "Cookie": full_cookie,
        }

    @staticmethod
    def _mobile_headers(sessionid: str, full_cookie: str) -> dict:
        csrf_token = IG.extract_csrf(full_cookie)
        return {
            "User-Agent": IG_ANDROID_UA,
            "Accept": "*/*",
            "Accept-Language": "en-US,en;q=0.9",
            "authorization": IG.to_bearer(sessionid),
            "X-CSRFToken": csrf_token,
            "X-IG-App-ID": "936619743392459",
            "Cookie": full_cookie,
        }

    @staticmethod
    def _enrich_user_profile(sessionid: str, full_cookie: str, current_username: str = "") -> dict:
        """
        Fetches username, full_name, and profile_pic_url across multiple Instagram endpoints
        so profile photo and username are reliably resolved even when web_form_data omits them.
        """
        uid = IG.extract_uid(sessionid)
        web_headers = IG._web_headers(sessionid, full_cookie)
        mobile_headers = IG._mobile_headers(sessionid, full_cookie)

        found_username = current_username
        found_full_name = ""
        found_pic = ""
        explicit_no_photo = False

        # 1. Try web and mobile current_user endpoints
        current_user_targets = [
            ("https://www.instagram.com/api/v1/accounts/current_user/?edit=true", web_headers),
            ("https://i.instagram.com/api/v1/accounts/current_user/?edit=true", mobile_headers),
        ]
        for url, hdrs in current_user_targets:
            try:
                r = requests.get(url, headers=hdrs, timeout=10)
                if r.status_code == 200 and r.text.strip().startswith("{"):
                    data = r.json()
                    user = data.get("user") if isinstance(data.get("user"), dict) else {}
                    if not found_username:
                        found_username = (user.get("username") or "").strip()
                    if not found_full_name:
                        found_full_name = (user.get("full_name") or "").strip()
                    has_anon = user.get("has_anonymous_profile_picture")
                    pic_candidate = (
                        user.get("profile_pic_url_hd")
                        or user.get("profile_pic_url")
                        or ""
                    ).strip()
                    if has_anon is True or IG._is_default_avatar(pic_candidate):
                        if has_anon is True:
                            explicit_no_photo = True
                    elif pic_candidate:
                        found_pic = pic_candidate
                        explicit_no_photo = False
                        break
            except Exception:
                continue

        # 2. Try users/{uid}/info/ endpoint (mobile + web) if photo or username is still missing
        if (not found_pic and not explicit_no_photo) or not found_username:
            info_targets = [
                (f"https://i.instagram.com/api/v1/users/{uid}/info/", mobile_headers),
                (f"https://www.instagram.com/api/v1/users/{uid}/info/", web_headers),
            ]
            for url, hdrs in info_targets:
                try:
                    r = requests.get(url, headers=hdrs, timeout=10)
                    if r.status_code == 200 and r.text.strip().startswith("{"):
                        data = r.json()
                        user = data.get("user") if isinstance(data.get("user"), dict) else {}
                        if not found_username:
                            found_username = (user.get("username") or "").strip()
                        if not found_full_name:
                            found_full_name = (user.get("full_name") or "").strip()
                        has_anon = user.get("has_anonymous_profile_picture")
                        hd_info = user.get("hd_profile_pic_url_info")
                        hd_url = hd_info.get("url", "") if isinstance(hd_info, dict) else ""
                        pic_candidate = (
                            hd_url
                            or user.get("profile_pic_url")
                            or ""
                        ).strip()
                        if has_anon is True or IG._is_default_avatar(pic_candidate):
                            if has_anon is True:
                                explicit_no_photo = True
                        elif pic_candidate:
                            found_pic = pic_candidate
                            explicit_no_photo = False
                            break
                except Exception:
                    continue

        # 3. Try web_profile_info/?username=... as final fallback for avatar
        if not found_pic and not explicit_no_photo and found_username:
            try:
                r = requests.get(
                    f"https://www.instagram.com/api/v1/users/web_profile_info/?username={found_username}",
                    headers=web_headers,
                    timeout=10,
                )
                if r.status_code == 200 and r.text.strip().startswith("{"):
                    data = r.json()
                    user = (data.get("data") or {}).get("user") or {}
                    pic_candidate = (
                        user.get("profile_pic_url_hd")
                        or user.get("profile_pic_url")
                        or ""
                    ).strip()
                    if pic_candidate and not IG._is_default_avatar(pic_candidate):
                        found_pic = pic_candidate
            except Exception:
                pass

        return {
            "username": found_username,
            "full_name": found_full_name,
            "profile_pic_url": found_pic if (found_pic and not explicit_no_photo) else "",
            "has_profile_photo": bool(found_pic and not explicit_no_photo),
        }

    @staticmethod
    def get_info(sessionid: str, full_cookie: str) -> dict:
        headers = IG._web_headers(sessionid, full_cookie)
        try:
            r = requests.get(
                "https://www.instagram.com/api/v1/accounts/edit/web_form_data/",
                headers=headers,
                timeout=15,
            )
            if r.status_code in (401, 403):
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
            if not r.text.strip().startswith("{"):
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
            data = r.json()
            if not data.get("form_data"):
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}

            u = data.get("form_data", {})
            first_name = (u.get("first_name") or "").strip()
            username = (u.get("username") or "").strip()
            form_pic = (u.get("profile_pic_url") or "").strip()

            enriched = IG._enrich_user_profile(sessionid, full_cookie, username)
            if not username:
                username = enriched["username"]
            if not first_name:
                first_name = enriched["full_name"]

            pic_url = enriched["profile_pic_url"]
            has_photo = enriched["has_profile_photo"]
            if not pic_url and form_pic and not IG._is_default_avatar(form_pic):
                pic_url = form_pic
                has_photo = True

            return {
                "status": True,
                "first_name": first_name,
                "username": username,
                "email": (u.get("email") or "").strip(),
                "phone_number": (u.get("phone_number") or "").strip(),
                "biography": u.get("biography") or "",
                "external_url": u.get("external_url") or "",
                "profile_pic_url": pic_url if has_photo else "",
                "has_profile_photo": bool(has_photo and pic_url),
            }
        except requests.exceptions.Timeout:
            return {"status": False, "error_code": "NETWORK_ERROR", "message": "Connection timed out. Please retry."}
        except requests.exceptions.RequestException as e:
            return {"status": False, "error_code": "NETWORK_ERROR", "message": f"Network error: {str(e)}"}
        except Exception as e:
            return {"status": False, "error_code": "UNKNOWN_ERROR", "message": str(e)}

    @staticmethod
    def change_profile(sessionid: str, info: dict, new_username: str, new_first_name: str, full_cookie: str) -> dict:
        bearer = IG.to_bearer(sessionid)
        uid = IG.extract_uid(sessionid)
        csrf_token = IG.extract_csrf(full_cookie)
        payload = {
            "_csrftoken": csrf_token,
            "_uid": uid,
            "_uuid": "6f8e51dd-6663-4d93-a5a2-9d9e23126837",
            "device_id": "android-ec0d029217328701",
            "email": (info.get("email") or "").strip(),
            "phone_number": (info.get("phone_number") or "").strip(),
            "username": new_username,
            "first_name": new_first_name,
            "biography": info.get("biography") or "",
            "external_url": info.get("external_url") or "",
            "chaining_enabled": "on",
        }
        headers = {
            "User-Agent": WEB_UA,
            "X-CSRFToken": csrf_token,
            "X-IG-App-ID": "936619743392459",
            "X-Requested-With": "XMLHttpRequest",
            "authorization": bearer,
            "Content-Type": "application/x-www-form-urlencoded",
            "Origin": "https://www.instagram.com",
            "Referer": "https://www.instagram.com/accounts/edit/",
            "Cookie": full_cookie,
        }
        try:
            r = requests.post(
                "https://www.instagram.com/api/v1/web/accounts/edit/",
                data=payload,
                headers=headers,
                timeout=20,
            )
            if r.status_code in (401, 403):
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
            if not r.text.strip().startswith("{"):
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
            res = r.json()
            if res.get("status") == "ok" or res.get("message") == "feedback_required" or res.get("user"):
                user_obj = res.get("user") if isinstance(res.get("user"), dict) else {}
                confirmed_first_name = user_obj.get("full_name") or user_obj.get("first_name") or new_first_name
                confirmed_username = user_obj.get("username") or new_username
                return {
                    "status": True,
                    "confirmed_first_name": confirmed_first_name,
                    "confirmed_username": confirmed_username,
                    "message": "Profile updated",
                }
            msg = str(res.get("message", "Unknown error"))
            lower_msg = msg.lower()
            if "login_required" in lower_msg or "checkpoint" in lower_msg or "challenge" in lower_msg:
                return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
            return {"status": False, "error_code": "API_ERROR", "message": msg}
        except requests.exceptions.Timeout:
            return {"status": False, "error_code": "NETWORK_ERROR", "message": "Request timed out. Please retry."}
        except requests.exceptions.RequestException as e:
            return {"status": False, "error_code": "NETWORK_ERROR", "message": f"Network error: {str(e)}"}
        except Exception as e:
            return {"status": False, "error_code": "UNKNOWN_ERROR", "message": str(e)}

    @staticmethod
    def remove_profile_picture(sessionid: str, full_cookie: str) -> dict:
        uid = IG.extract_uid(sessionid)
        csrf_token = IG.extract_csrf(full_cookie)
        web_headers = {
            "User-Agent": WEB_UA,
            "Accept": "*/*",
            "Accept-Language": "en-US,en;q=0.9",
            "X-CSRFToken": csrf_token,
            "X-Instagram-AJAX": "1",
            "X-IG-App-ID": "936619743392459",
            "X-Requested-With": "XMLHttpRequest",
            "authorization": IG.to_bearer(sessionid),
            "Content-Type": "application/x-www-form-urlencoded",
            "Origin": "https://www.instagram.com",
            "Referer": "https://www.instagram.com/accounts/edit/",
            "Cookie": full_cookie,
        }
        mobile_headers = IG._mobile_headers(sessionid, full_cookie)
        mobile_headers["Content-Type"] = "application/x-www-form-urlencoded"

        payload = {
            "_csrftoken": csrf_token,
            "_uid": uid,
            "_uuid": "6f8e51dd-6663-4d93-a5a2-9d9e23126837",
        }
        attempts = [
            ("https://www.instagram.com/accounts/remove_profile_picture/", web_headers, {}),
            ("https://www.instagram.com/api/v1/web/accounts/remove_profile_picture/", web_headers, payload),
            ("https://i.instagram.com/api/v1/accounts/remove_profile_picture/", mobile_headers, payload),
        ]
        last_error = "Failed to remove profile photo"
        for url, hdrs, data_body in attempts:
            try:
                r = requests.post(url, data=data_body, headers=hdrs, timeout=15)
                if r.status_code in (401, 403):
                    return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
                if r.status_code == 404:
                    continue
                if not r.text.strip().startswith("{"):
                    continue
                res = r.json()
                user_obj = res.get("user") if isinstance(res.get("user"), dict) else {}
                if (
                    res.get("status") == "ok"
                    or res.get("has_anonymous_profile_picture") is True
                    or user_obj.get("has_anonymous_profile_picture") is True
                    or bool(user_obj)
                ):
                    return {"status": True, "message": "Profile photo removed"}
                msg = str(res.get("message", "Failed to remove profile photo"))
                if "login_required" in msg.lower() or "checkpoint" in msg.lower():
                    return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
                last_error = msg
            except requests.exceptions.Timeout:
                return {"status": False, "error_code": "NETWORK_ERROR", "message": "Request timed out. Please retry."}
            except requests.exceptions.RequestException as e:
                return {"status": False, "error_code": "NETWORK_ERROR", "message": f"Network error: {str(e)}"}
            except Exception as e:
                last_error = str(e)
        return {"status": False, "error_code": "API_ERROR", "message": last_error}


def _normalize_cookie(raw_cookie: str):
    cleaned = IG.clean_cookie(raw_cookie)
    if not cleaned:
        return None, None, {"status": False, "error_code": "INVALID_COOKIE", "message": "Cookie Invalid or Expired"}
    sid = IG.extract_sessionid(cleaned)
    if not sid or not IG.validate(sid):
        return None, None, {"status": False, "error_code": "INVALID_COOKIE", "message": "Cookie Invalid or Expired"}
    return cleaned, sid, None


def load_cookie_info(raw_cookie: str) -> str:
    cleaned, sid, err = _normalize_cookie(raw_cookie)
    if err is not None:
        return json.dumps(err)
    info = IG.get_info(sid, cleaned)
    return json.dumps(info)


def confirm_profile_changes(raw_cookie: str, new_first_name: str, new_username: str) -> str:
    cleaned, sid, err = _normalize_cookie(raw_cookie)
    if err is not None:
        return json.dumps(err)

    info = IG.get_info(sid, cleaned)
    if not info.get("status"):
        return json.dumps(info)

    old_first_name = info.get("first_name", "") or ""
    old_username = info.get("username", "") or ""

    target_first_name = (new_first_name or "").strip() or old_first_name
    target_username = (new_username or "").strip().lstrip("@") or old_username

    if not target_first_name and not target_username:
        return json.dumps({
            "status": False,
            "error_code": "VALIDATION_ERROR",
            "message": "First Name or Username cannot be empty."
        })

    result = IG.change_profile(sid, info, target_username, target_first_name, cleaned)
    if not result.get("status"):
        return json.dumps(result)

    return json.dumps({
        "status": True,
        "old_first_name": old_first_name,
        "new_first_name": target_first_name,
        "old_username": old_username,
        "new_username": target_username,
        "message": "Profile updated successfully",
    })


def remove_profile_photo(raw_cookie: str) -> str:
    cleaned, sid, err = _normalize_cookie(raw_cookie)
    if err is not None:
        return json.dumps(err)
    res = IG.remove_profile_picture(sid, cleaned)
    return json.dumps(res)


def live_check(raw_cookie: str) -> str:
    return load_cookie_info(raw_cookie)
