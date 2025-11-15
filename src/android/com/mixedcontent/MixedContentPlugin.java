package com.mixedcontent;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.apache.cordova.CordovaWebView;
import org.apache.cordova.CordovaInterface;
import org.json.JSONArray;
import org.json.JSONException;
import android.webkit.WebSettings;
import android.os.Build;

public class MixedContentPlugin extends CordovaPlugin {

    @Override
    public void initialize(CordovaInterface cordova, CordovaWebView webView) {
        super.initialize(cordova, webView);
        // Enable mixed content by default
        enableMixedContent();
    }

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        if (action.equals("enable")) {
            this.enableMixedContent();
            callbackContext.success("Mixed content enabled");
            return true;
        } else if (action.equals("disable")) {
            this.disableMixedContent();
            callbackContext.success("Mixed content disabled");
            return true;
        } else if (action.equals("setMode")) {
            String mode = args.getString(0);
            this.setMixedContentMode(mode, callbackContext);
            return true;
        }
        return false;
    }

    private void enableMixedContent() {
        cordova.getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    WebSettings settings = webView.getSettings();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
                    }
                } catch (Exception e) {
                    android.util.Log.e("MixedContentPlugin", "Error enabling mixed content: " + e.getMessage());
                }
            }
        });
    }

    private void disableMixedContent() {
        cordova.getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    WebSettings settings = webView.getSettings();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
                    }
                } catch (Exception e) {
                    android.util.Log.e("MixedContentPlugin", "Error disabling mixed content: " + e.getMessage());
                }
            }
        });
    }

    private void setMixedContentMode(final String mode, final CallbackContext callbackContext) {
        cordova.getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    WebSettings settings = webView.getSettings();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                        switch (mode.toLowerCase()) {
                            case "always":
                                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
                                callbackContext.success("Mixed content mode set to ALWAYS_ALLOW");
                                break;
                            case "never":
                                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
                                callbackContext.success("Mixed content mode set to NEVER_ALLOW");
                                break;
                            case "compatibility":
                                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
                                callbackContext.success("Mixed content mode set to COMPATIBILITY_MODE");
                                break;
                            default:
                                callbackContext.error("Invalid mode. Use 'always', 'never', or 'compatibility'");
                        }
                    } else {
                        callbackContext.success("Mixed content settings not available on Android < 5.0");
                    }
                } catch (Exception e) {
                    callbackContext.error("Error setting mixed content mode: " + e.getMessage());
                }
            }
        });
    }
}
