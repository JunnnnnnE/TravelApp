package com.travelapp.kata.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.math.BigInteger;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class User_Util {



    public static class UDialog {


        public static void show(final Activity actActivity, int strTitle, int strContent, int strOk) {
            show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strOk), null);
        }

        public static void show(final Activity actActivity, String strTitle, String strContent, String strOk, DialogInterface.OnClickListener onClickListener, DialogInterface.OnCancelListener onCancelListener) {
            show(actActivity, strTitle, strContent, strOk, null);
        }

        public static void show(final Activity actActivity, int strTitle, int strContent, int strOk, DialogInterface.OnClickListener OnOkClick) {
            show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strOk), OnOkClick);
        }

        public static void show(final Activity actActivity, String strTitle, String strContent, String strOk, DialogInterface.OnClickListener OnOkClick) {
            AlertDialog.Builder ad = new AlertDialog.Builder(actActivity);

            ad.setTitle(strTitle);
            ad.setMessage(strContent);
            ad.setCancelable(false);

            if (OnOkClick != null) {
                ad.setPositiveButton(strOk, OnOkClick);
            } else {
                ad.setPositiveButton(strOk, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {

                    }
                });
            }

            User_Value.m_alertDialog = ad.create();
            User_Value.m_alertDialog.show();
        }

        public static void show(final Activity actActivity, int strTitle, int strContent, int strOk, int strCancel
                , DialogInterface.OnClickListener OnOkClick, DialogInterface.OnClickListener OnCancelClick) {
            show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strOk), actActivity.getString(strCancel), OnOkClick, OnCancelClick);
        }

        // 확인, 취소
        public static void show(final Activity actActivity, String strTitle, String strContent, String strOk, String strCancel, DialogInterface.OnClickListener OnOkClick, DialogInterface.OnClickListener OnCancelClick) {


            AlertDialog.Builder ad = new AlertDialog.Builder(actActivity);

            ad.setTitle(strTitle);
            ad.setMessage(strContent);
            ad.setCancelable(false);

            if (OnOkClick != null) {
                ad.setPositiveButton(strOk, OnOkClick);
            }

            if (OnCancelClick != null) {
                ad.setNeutralButton(strCancel, OnCancelClick);
            } else {
                ad.setNeutralButton(strCancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        dialog.cancel();

                    }
                });
            }


            User_Value.m_alertDialog = ad.create();
            User_Value.m_alertDialog.show();

        }

        public static void show(final Activity actActivity, LinearLayout linear, int iTextViewId, int strTitle, int strContent, int strOk, int strCancel
                , DialogInterface.OnClickListener OnOkClick, DialogInterface.OnClickListener OnCencelClick) {
            show(actActivity, linear, iTextViewId, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strOk), actActivity.getString(strCancel), OnOkClick, OnCencelClick);

        }

        public static void show(final Activity actActivity, LinearLayout linear, int iTextViewId, String strTitle, String strContent, String strOk, String strCancel
                , DialogInterface.OnClickListener OnOkClick, DialogInterface.OnClickListener OnCancelClick) {


            AlertDialog.Builder ad = new AlertDialog.Builder(actActivity);

            ad.setView(linear);
            if (iTextViewId != -1)
                ((TextView) linear.findViewById(iTextViewId)).setText(" " + strContent);

            ad.setTitle(strTitle);
            ad.setCancelable(false);

            if (OnOkClick != null) {
                ad.setPositiveButton(strOk, OnOkClick);
            }

            if (OnOkClick != null) {
                ad.setNeutralButton(strCancel, OnCancelClick);
            } else {
                ad.setNeutralButton(strCancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // TODO Auto-generated method stub
                        dialog.cancel();

                    }
                });
            }


            User_Value.m_alertDialog = ad.create();
            User_Value.m_alertDialog.show();
        }
    }

	public static class UToast {
		public static void showToast(Context context, CharSequence text) {
			Toast toast = Toast.makeText(context, text, Toast.LENGTH_LONG);
			toast.show();
		}

		public static void showToast(CharSequence text) {
			showToast(User_Value.m_ActActivity, text);
		}

		public static void showToast(Context context, int res) {
			Toast.makeText(context, res, Toast.LENGTH_LONG).show();
		}

		public static void showToast(int res) {
			showToast(User_Value.m_ActActivity, res);
		}

		public static void showShortToast(Context context, CharSequence text) {
			Toast toast = Toast.makeText(context, text, Toast.LENGTH_SHORT);
			toast.show();
		}

		public static void showShortToast(CharSequence text) {
			showShortToast(User_Value.m_ActActivity, text);
		}

		public static void showShortToast(Context context, int res) {
			Toast.makeText(context, res, Toast.LENGTH_SHORT).show();
		}

		public static void showShortToast(int res) {
			showShortToast(User_Value.m_ActActivity, res);
		}
	}

	public static class UProgressDialog {
		public static void dismiss(ProgressDialog progressDialog) {
			if (progressDialog != null || progressDialog.isShowing()) {
				progressDialog.dismiss();
			}

		}

		//STYLE_SPINNER
		public static ProgressDialog show(final Activity actActivity, int strTitle, int strContent, boolean bCancel) {
			return show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), "", bCancel, null);
		}

		public static ProgressDialog show(final Activity actActivity, String strTitle, String strContent, boolean bCancel) {
			return show(actActivity, strTitle, strContent, "", bCancel, null);
		}

		public static ProgressDialog show(final Activity actActivity, int strTitle, int strContent, int strCancel, boolean bCancel, DialogInterface.OnClickListener OnCencelClick) {
			return show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strCancel), bCancel, OnCencelClick);
		}

		public static ProgressDialog show(final Activity actActivity, String strTitle, String strContent, String strCancel, boolean bCancel, DialogInterface.OnClickListener OnCencelClick) {

			ProgressDialog pd = new ProgressDialog(actActivity);
			pd.setProgressStyle(ProgressDialog.STYLE_SPINNER);

			pd.setCancelable(bCancel);

			if (!TextUtils.isEmpty(strTitle)) {
				pd.setTitle(strTitle);
			}

			pd.setMessage(strContent);

			if (OnCencelClick != null) {
				pd.setButton(DialogInterface.BUTTON_NEGATIVE, strCancel, OnCencelClick);
			}
			pd.show();
			return pd;
		}

		//STYLE_HORIZONTAL

		public static ProgressDialog show(final Activity actActivity, int strTitle, int strContent, boolean bCancel, int iMaxProgress) {
			return show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), "", bCancel, iMaxProgress, null);
		}

		public static ProgressDialog show(final Activity actActivity, String strTitle, String strContent, boolean bCancel, int iMaxProgress) {
			return show(actActivity, strTitle, strContent, "", bCancel, iMaxProgress, null);
		}

		public static ProgressDialog show(final Activity actActivity, int strTitle, int strContent, int strCancel, int iMaxProgress, boolean bCancel, DialogInterface.OnClickListener OnCencelClick) {
			return show(actActivity, actActivity.getString(strTitle), actActivity.getString(strContent), actActivity.getString(strCancel), bCancel, iMaxProgress, OnCencelClick);
		}

		public static ProgressDialog show(final Activity actActivity, String strTitle, String strContent, String strCancel, boolean bCancel, int iMaxProgress, DialogInterface.OnClickListener OnCencelClick) {
			ProgressDialog pd = new ProgressDialog(actActivity);
			pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
			pd.setCancelable(bCancel);
			pd.setMax(iMaxProgress);

			if (!TextUtils.isEmpty(strTitle)) {
				pd.setTitle(strTitle);
			}

			pd.setMessage(strContent);

			if (OnCencelClick != null) {
				pd.setButton(DialogInterface.BUTTON_NEGATIVE, strCancel, OnCencelClick);
			}

			pd.show();

			return pd;

		}

	}

	public static class USharedPreference {
		/**
		 * <pre>
		 * String 데이터를 저장합니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @param value   값
		 */
		public static void putSharedPreference(Context context, String key, String value) {
			SharedPreferences prefs =
					PreferenceManager.getDefaultSharedPreferences(context);

			SharedPreferences.Editor editor = prefs.edit();

			editor.putString(key, value);
			editor.commit();
		}

		/**
		 * <pre>
		 * Boolean 데이터를 저장합니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @param value   값
		 */
		public static void putSharedPreference(Context context, String key, boolean value) {
			SharedPreferences prefs =

					PreferenceManager.getDefaultSharedPreferences(context);
			SharedPreferences.Editor editor = prefs.edit();

			editor.putBoolean(key, value);
			editor.commit();
		}

		/**
		 * <pre>
		 * 데이터를 삭제합니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 */
		public static void removeSharedPreference(Context context, String key) {
			SharedPreferences prefs =

					PreferenceManager.getDefaultSharedPreferences(context);
			SharedPreferences.Editor editor = prefs.edit();

			editor.remove(key);
			editor.commit();
		}

		/**
		 * <pre>
		 * Integer 데이터를 저장합니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @param value   값
		 */
		public static void putSharedPreference(Context context, String key, int value) {
			SharedPreferences prefs =

					PreferenceManager.getDefaultSharedPreferences(context);
			SharedPreferences.Editor editor = prefs.edit();

			editor.putInt(key, value);
			editor.commit();
		}

		/**
		 * <pre>
		 * String 데이터를 읽어옵니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @return 읽어온 값, 값이 없을 경우 null이 반환된다.
		 */
		public static String getSharedPreference(Context context, String key) {
			SharedPreferences prefs =
					PreferenceManager.getDefaultSharedPreferences(context);

			return prefs.getString(key, null);
		}

		/**
		 * <pre>
		 * Boolean 데이터를 읽어옵니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @return 읽어온 값, 값이 없을 경우 false가 반환된다.
		 */
		public static boolean getBooleanSharedPreference(Context context, String key) {
			SharedPreferences prefs =
					PreferenceManager.getDefaultSharedPreferences(context);

			return prefs.getBoolean(key, false);
		}

		/**
		 * <pre>
		 * Int 데이터를 읽어옵니다.
		 * </pre>
		 *
		 * @param context 컨텍스트
		 * @param key     키
		 * @return 읽어온 값, 값이 없을 경우 0이 반환된다.
		 */
		public static int getIntSharedPreference(Context context, String key) {
			SharedPreferences prefs =
					PreferenceManager.getDefaultSharedPreferences(context);

			return prefs.getInt(key, 0);
		}

		public static int getSharedColumnSize(Context context, String key, int defSize) {
			int iSize = -1;
			key = context.getClass().getName() + "." + key;
			iSize = getIntSharedPreference(context, key) == 0 ? defSize : getIntSharedPreference(context, key);

			return iSize;
		}

	}





	public static class UDate {
		public static Date strToDate(String date) throws ParseException {
			date = date.replace("-", "");

			SimpleDateFormat dataFormat = new SimpleDateFormat("yyyyMMdd");

			Date result = new Date();

			try {
				result = dataFormat.parse(date);
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				throw e;
			}

			return result;

			// 월 : 0은 01월 11은 12월  연도는 1970년도 기준이다.
			//			return new Date(Date.UTC( Integer.valueOf(date.substring(0, 4)) - 1970, Integer.valueOf(date.substring(4, 6)) -1, Integer.valueOf(date.substring(6, 8)), 0, 0, 0 ));

		}

		public static String firstDayDateToStr() {

			SimpleDateFormat dataFormat = new SimpleDateFormat("yyyy-MM-01");
			return dataFormat.format(nowDate());
		}

		public static String nowDateToStr() {

			SimpleDateFormat dataFormat = new SimpleDateFormat("yyyy-MM-dd");
			return dataFormat.format(nowDate());
		}

		public static String nowDateToStr(String format) {

			SimpleDateFormat dataFormat = new SimpleDateFormat(format);
			return dataFormat.format(nowDate());
		}

		public static String nowDateToCalcDay(int calcDay) {
			String[] strs = nowDateToStr().split("-");
			Calendar cal = Calendar.getInstance();
			cal.setTime(nowDate());
			cal.add(cal.DATE, calcDay);
			String year = String.valueOf(cal.get(cal.YEAR));
			String month = String.valueOf(cal.get(cal.MONTH) + 1);
			String day = String.valueOf(cal.get(cal.DATE));
			if (month.length() < 2) month = "0" + month;
			if (day.length() < 2) day = "0" + day;

			return year + "-" + month + "-" + day;


		}

		public static String lastDayDataToStr() {

			String[] strs = nowDateToStr().split("-");
			Calendar cal = Calendar.getInstance();
			cal.set(Calendar.YEAR, Integer.parseInt(strs[0]));
			cal.set(Calendar.MONTH, Integer.parseInt(strs[1]) - 1);
			int lastDate = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
			return strs[0] + "-" + strs[1] + "-" + String.format("%02d", lastDate);
		}


		public static String DateToStr(Date date) {

			SimpleDateFormat dataFormat = new SimpleDateFormat("yyyy-MM-dd");
			return dataFormat.format(date);
		}

		public static String nowTimeToStr() {

			SimpleDateFormat dataFormat = new SimpleDateFormat("a hh시 mm분");
			return dataFormat.format(nowDate());
		}

		public static String StringToDataString(String str, String type) {

			if (TextUtils.isEmpty(str) || str.getBytes().length != 8) {
				return "";
			}

			return str.substring(0, 4) + type + str.substring(4, 6) + type + str.substring(6, 8);
		}

		public static Date nowDate() {
			SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");

			Date date;

			try {
				date = dateFormat.parse(User_Value.DB_TODAY);
			} catch (ParseException e) {
				date = nowDate_System();
			}

			return date;
		}

		public static Date nowDate_System() {
			long now = System.currentTimeMillis();
			Date date = new Date(now);
			return date;
		}
	}


	public static class UByte {
		/**
		 * Byte Array 로된 Mac Address를 String로 변환 합니다.
		 *
		 * @param mac
		 * @return
		 */
		public static String macToString(byte[] mac) {
			String result = "";
			if (mac != null && mac.length == 6) {
				for (int i = mac.length - 1; i >= 0; i--) {
					if (i == mac.length - 1) {
						result = ByteUtil.toHexString(mac[i]);
					} else {
						result = result + ":" + ByteUtil.toHexString(mac[i]);
					}
				}

				return result;
			}
			return null;
		}

		/**
		 * Mac Address를 byte로 변경 합니다.
		 *
		 * @param mac
		 * @return
		 */
		public static byte[] convertMacAddress(String mac) {
			String[] splits = mac.split(":");
			byte[] result = new byte[6];

			for (int i = splits.length - 1; i >= 0; i--) {
				BigInteger bi = new BigInteger(splits[i], 16);
				result[(splits.length - 1) - i] = (byte) bi.intValue();
			}

			return result;
		}

		/**
		 * Returns an hexadecimal string representation of the given byte array, where each byte is represented by two
		 * hexadecimal characters and padded with a zero if its value is comprised between 0 and 15 (inclusive).
		 * As an example, this method will return "6d75636f0a" when called with the byte array {109, 117, 99, 111, 10}.
		 *
		 * @param bytes the array of bytes for which to get an hexadecimal string representation
		 * @return an hexadecimal string representation of the given byte array
		 */

		/**
		 * byte를 String로 변환합니다.
		 *
		 * @param b
		 * @return
		 */
		public static String toHexString(byte b) {
			String hexByte;
			hexByte = Integer.toHexString(b & 0xFF).toUpperCase();
			if (hexByte.length() == 1) {
				hexByte = "0" + hexByte;
			}
			return hexByte;
		}

		/**
		 * byte[]를 string로 변경합니다. 변환시 1바이트 단위로 space가 삽입됩니다.
		 *
		 * @param bytes 변환 할 데이터
		 * @return
		 */
		public static String toHexString(byte[] bytes) {
			if (bytes == null || bytes.length == 0) return "00";
			StringBuffer sb = new StringBuffer();

			int bytesLen = bytes.length;
			String hexByte;
			for (int i = 0; i < bytesLen; i++) {
				hexByte = Integer.toHexString(bytes[i] & 0xFF).toUpperCase();
				if (hexByte.length() == 1) sb.append('0');
				sb.append(hexByte);
				sb.append(" ");
			}

			return sb.toString();
		}

		/**
		 * byte[]를 string로 변경합니다. 변환시 1바이트 단위로 space가 삽입됩니다.
		 *
		 * @param bytes  변환할 데이터
		 * @param length 변환 할 길이
		 * @return
		 */
		public static String toHexString(byte[] bytes, int length) {
			if (bytes == null || bytes.length < length) return "00";
			StringBuffer sb = new StringBuffer();

			int bytesLen = length;
			String hexByte;
			for (int i = 0; i < bytesLen; i++) {
				hexByte = Integer.toHexString(bytes[i] & 0xFF).toUpperCase();
				if (hexByte.length() == 1) sb.append('0');
				sb.append(hexByte);
				sb.append(" ");
			}

			return sb.toString();
		}

		/**
		 * byte array를 서로 비교합니다.
		 *
		 * @param ba1
		 * @param ba2
		 * @return 같을 경우 true, 다른 경우 false
		 */
		public static boolean compare(byte[] ba1, byte[] ba2) {

			if (ba1.length != ba2.length) {
				return false;
			} else {
				for (int i = 0; i < ba1.length; i++) {
					if (ba1[i] != ba2[i]) {
						return false;
					}
				}
				return true;
			}
		}

		/**
		 * byte[]를 int로 변경합니다.(4개 바이트를 넘을 경우 제대로 동작하지 않습니다.)
		 *
		 * @param ba
		 * @return
		 */
		public static int toInt(byte[] ba) {
			int result = 0;
			for (int i = 0; i < ba.length; i++) {
				result = (result << 8) | (ba[i] & 0x000000FF);
			}
			return result;
		}

		/**
		 * byte array를 length 만큼 확장 합니다.(0x00) 으로 채움
		 *
		 * @param val
		 * @param length
		 * @return
		 */
		public static byte[] expend(byte[] val, int length) {
			byte[] result = new byte[length];
			System.arraycopy(val, 0, result, 0, val.length);
			if (val.length < length) {
				int diff = length - val.length;
				byte[] dummy = new byte[diff];
				for (int i = 0; i < diff; i++) dummy[i] = 0x00;
				System.arraycopy(dummy, 0, result, val.length, diff);
			}
			return result;
		}

		/**
		 * byte의 부호비트를 무시하고 int로 변환합니다.
		 *
		 * @param b
		 * @return
		 */
		public static int unsignedByteToInt(byte b) {
			return (int) b & 0xFF;
		}

		/**
		 * crc 처리용 상수
		 */
		public static final byte r1[] = {(byte) 0x00, (byte) 0x5e, (byte) 0xbc, (byte) 0xe2, (byte) 0x61, (byte) 0x3f, (byte) 0xdd, (byte) 0x83, (byte) 0xc2, (byte) 0x9c, (byte) 0x7e, (byte) 0x20, (byte) 0xa3, (byte) 0xfd, (byte) 0x1f, (byte) 0x41};

		/**
		 * crc 처리용 상수
		 */
		public static final byte r2[] = {(byte) 0x00, (byte) 0x9d, (byte) 0x23, (byte) 0xbe, (byte) 0x46, (byte) 0xdb, (byte) 0x65, (byte) 0xf8, (byte) 0x8c, (byte) 0x11, (byte) 0xaf, (byte) 0x32, (byte) 0xca, (byte) 0x57, (byte) 0xe9, (byte) 0x74};

		/**
		 * crc8을 생성합니다.
		 *
		 * @param cCrc
		 * @param cData
		 * @return
		 */
		public static byte CRC8Byte(byte cCrc, byte cData) {
			byte i = (byte) ((cData ^ cCrc) & 0xff);
			cCrc = (byte) (r1[i & 0xf] ^ r2[(i >> 4) & 0x0f]);
			return cCrc;
		}

		/**
		 * crc8를 생성합니다.
		 *
		 * @param crc_in
		 * @param buff
		 * @param count
		 * @return
		 */
		public static byte getCRC8(byte crc_in, byte[] buff, int count) {
			byte rtn;
			byte inx;

			rtn = crc_in;
			for (int i = 0; i < count; i++) {
				inx = (byte) ((rtn ^ buff[i]) & 0xff);
				rtn = (byte) (r1[inx & 0x0f] ^ r2[(inx >> 4) & 0x0f]);
			}
			return rtn;
		}

		/**
		 * 16진수 문자열을 byte array로 변환 합니다.(단, 문자열 길이는 짝수만)
		 *
		 * @param val
		 * @return
		 */
		public static byte[] hexStringToByteArray(String val) {
			if (val.length() % 2 != 0) return null;

			byte[] result = new byte[val.length() / 2];
			for (int i = 0; i < val.length(); i = i + 2) {
				String s = val.substring(i, i + 2);
				//Log.d(TAG, "hexStringToByteArray - " + s);
				result[i == 0 ? 0 : i / 2] = (byte) (Integer.parseInt(s, 16) & 0x000000FF);
			}
			return result;
		}

		/**
		 * int를 byte array로 변경합니다.
		 *
		 * @param val
		 * @return 변환된 byte[] (4 byte)
		 */
		public static byte[] toByteArray(int val) {
			return new byte[]{(byte) (val >>> 24), (byte) (val >>> 16), (byte) (val >>> 8), (byte) val};
		}

		/**
		 * int를 byte array로 변환합니다.
		 * 변환된 바이트 중 지정된 길이 만큼을 반환합니다.
		 * 변환 후의 바이트 수를 고려해서 사용해 주세요.
		 *
		 * @param val
		 * @param len
		 * @return 변환된 byte array
		 */
		public static byte[] toByteArray(int val, int len) {
			if (len > 4 || len < 0) {
				return null;
			}

			if (val > Math.pow(256, len)) {
				return null;
			}
			byte[] ba = new byte[]{(byte) (val >>> 24), (byte) (val >>> 16), (byte) (val >>> 8), (byte) val};

			byte[] result = new byte[len];

			System.arraycopy(ba, ba.length - len, result, 0, len);

			return result;
		}

		/**
		 * XOR Checksum을 생성합니다.
		 * JRM-700용이며, 0으로 시작하는 인덱스 값을 기준으로 1번째부터 n - 2까지의 패킷에 대한 check sum 을 반환합니다.
		 *
		 * @param packet
		 * @return XOR checksum
		 */
		public static byte getCheckSum(byte[] packet) {
			byte bcc = 0x00;
			for (int i = 1; i < packet.length - 2; i++) {
				bcc = (byte) (bcc ^ packet[i]);
			}
			return bcc;
		}

		/**
		 * null(0x00) 으로 끝나는 문자열(byte array)를 String 타입으롤 변환합니다.
		 *
		 * @param strArray
		 * @return
		 */
		public static String byteArrayToString(byte[] strArray) {
			int idx = 0;
			for (int i = 0; i < strArray.length; i++) {
				if (strArray[i] == 0x00) { // null
					break;
				} else {
					idx++;
				}
			}

			return new String(strArray, 0, idx);
		}

		/**
		 * Byte Array를 지정된 size 크기로 잘라서 2차원 Byte Array로 반환합니다.
		 *
		 * @param fullpacket
		 * @param size
		 * @return
		 */
		public static byte[][] splitBytes(byte[] fullpacket, int size) {
			int len = (fullpacket.length % size) == 0 ? (fullpacket.length / size) : (fullpacket.length / size) + 1;
			byte[][] packets = new byte[len][];

			for (int i = 0; i < packets.length; i++) {
				int length = size;
				if (i == (packets.length - 1)) {
					length = fullpacket.length - (i * size);
				}
				byte[] temp = new byte[length];
				System.arraycopy(fullpacket, i * size, temp, 0, length);
				packets[i] = temp;
			}

			return packets;
		}

		/**
		 * byte array의 일부분을 카피해 새로운 byte array를 만듭니다.
		 *
		 * @param src    - 원본 byte array
		 * @param offset - 복사 시작 위치
		 * @param length - 복사할 길이
		 * @return 복사된 byte array
		 */
		public static byte[] copyOf(byte[] src, int offset, int length) {
			byte[] result = new byte[length];
			System.arraycopy(src, offset, result, 0, length);

			return result;
		}


	}

}