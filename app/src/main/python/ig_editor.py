# -*- coding: utf-8 -*-
"""
Instagram Cookie Profile Editor (Chaquopy Module)
Supports explicit user-triggered Cookie validation, fetching profile info & avatar,
removing profile picture, updating First Name & Username, and Live Check.
No auto-push or background posting logic.
"""

import base64
import json
import re
import requests


class IG:
    @staticmethod
    def clean_cookie(raw: str) -> str:
        raw = (raw or "").strip()
        if not raw:
            return ""
        if "datr=" in raw:
            return raw[raw.find("datr="):]
        if "sessionid=" in raw:
            return raw[raw.find("sessionid="):]
        return raw

    @staticmethod
    def extract_sessionid(raw: str) -> str:
        m = re.search(r"sessionid=([^;\s]+)", (raw or "").strip())
        return m.group(1).strip() if m else (raw or "").strip()

    @staticmethod
    def to_bearer(sessionid: str) -> str:
        uid = sessionid.replace("%3A", ":").split(":")[0]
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
        # Instagram's default anonymous silhouette avatar URLs typically contain these markers
        return "44884218_345707102882519" in lower or "default_profile" in lower

    @staticmethod
    def _fetch_profile_photo(sessionid: str, full_cookie: str) -> tuple:
        """Fetch profile_pic_url and has_profile_photo from current_user endpoint."""
        bearer = IG.to_bearer(sessionid)
        headers = {
            "User-Agent": "Mozilla/5.0",
            "Accept": "*/*",
            "authorization": bearer,
            "x-ig-app-id": "936619743392459",
            "Origin": "https://www.instagram.com",
            "Cookie": full_cookie,
        }
        try:
            r = requests.get(
                "https://www.instagram.com/api/v1/accounts/current_user/?edit=true",
                headers=headers,
                timeout=12,
            )
            if r.status_code == 200 and r.text.strip().startswith("{"):
                data = r.json()
                user = data.get("user") if isinstance(data.get("user"), dict) else {}
                pic_url = (user.get("profile_pic_url") or "").strip()
                has_anon = user.get("has_anonymous_profile_picture")
                if has_anon is True or IG._is_default_avatar(pic_url):
                    return "", False
                if pic_url:
                    return pic_url, True
        except Exception:
            pass
        return "", False

    @staticmethod
    def get_info(sessionid: str, full_cookie: str) -> dict:
        bearer = IG.to_bearer(sessionid)
        headers = {
            "User-Agent": "Mozilla/5.0",
            "Accept": "*/*",
            "authorization": bearer,
            "x-ig-app-id": "936619743392459",
            "Origin": "https://www.instagram.com",
            "Cookie": full_cookie,
        }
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
            form_pic = (u.get("profile_pic_url") or "").strip()
            pic_url, has_photo = IG._fetch_profile_photo(sessionid, full_cookie)
            if not pic_url and form_pic and not IG._is_default_avatar(form_pic):
                pic_url = form_pic
                has_photo = True

            return {
                "status": True,
                "first_name": u.get("first_name", "") or "",
                "username": u.get("username", "") or "",
                "email": u.get("email", "") or "",
                "phone_number": u.get("phone_number", "") or "",
                "biography": u.get("biography", "") or "",
                "external_url": u.get("external_url", "") or "",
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
        uid = sessionid.replace("%3A", ":").split(":")[0]
        csrf_match = re.search(r"csrftoken=([^;\s]+)", full_cookie)
        csrf_token = csrf_match.group(1) if csrf_match else "missing"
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
            "User-Agent": "Mozilla/5.0",
            "X-CSRFToken": csrf_token,
            "X-IG-App-ID": "936619743392459",
            "authorization": bearer,
            "Content-Type": "application/x-www-form-urlencoded",
            "Origin": "https://www.instagram.com",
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
        bearer = IG.to_bearer(sessionid)
        uid = sessionid.replace("%3A", ":").split(":")[0]
        csrf_match = re.search(r"csrftoken=([^;\s]+)", full_cookie)
        csrf_token = csrf_match.group(1) if csrf_match else "missing"
        headers = {
            "User-Agent": "Mozilla/5.0",
            "X-CSRFToken": csrf_token,
            "X-IG-App-ID": "936619743392459",
            "authorization": bearer,
            "Content-Type": "application/x-www-form-urlencoded",
            "Origin": "https://www.instagram.com",
            "Cookie": full_cookie,
        }
        payload = {
            "_csrftoken": csrf_token,
            "_uid": uid,
            "_uuid": "6f8e51dd-6663-4d93-a5a2-9d9e23126837",
        }
        endpoints = [
            "https://www.instagram.com/api/v1/web/accounts/remove_profile_picture/",
            "https://www.instagram.com/api/v1/accounts/remove_profile_picture/",
        ]
        last_error = "Failed to remove profile photo"
        for url in endpoints:
            try:
                r = requests.post(url, data=payload, headers=headers, timeout=15)
                if r.status_code in (401, 403):
                    return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
                if r.status_code == 404:
                    continue
                if not r.text.strip().startswith("{"):
                    return {"status": False, "error_code": "EXPIRED_COOKIE", "message": "Cookie Invalid or Expired"}
                res = r.json()
                if res.get("status") == "ok" or res.get("user") or res.get("has_anonymous_profile_picture") is True:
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
