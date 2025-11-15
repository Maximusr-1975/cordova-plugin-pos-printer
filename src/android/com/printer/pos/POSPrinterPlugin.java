package com.printer.pos;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;
import org.json.JSONException;
import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.OutputStreamWriter;
import java.io.IOException;
import android.util.Base64;

public class POSPrinterPlugin extends CordovaPlugin {
    private static final int SOCKET_TIMEOUT_MS = 5000; // 5 second timeout

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) throws JSONException {
        if (action.equals("print")) {
            String ip = args.getString(0);
            int port = args.getInt(1);
            String data = args.getString(2);
            this.print(ip, port, data, callbackContext);
            return true;
        } else if (action.equals("printHTML")) {
            String ip = args.getString(0);
            int port = args.getInt(1);
            String htmlContent = args.getString(2);
            this.printHTML(ip, port, htmlContent, callbackContext);
            return true;
        } else if (action.equals("testConnection")) {
            String ip = args.getString(0);
            int port = args.getInt(1);
            this.testConnection(ip, port, callbackContext);
            return true;
        }
        return false;
    }

    private void print(final String ip, final int port, final String data, final CallbackContext callbackContext) {
        cordova.getThreadPool().execute(new Runnable() {
            public void run() {
                Socket socket = null;
                OutputStreamWriter outputStream = null;
                try {
                    socket = new Socket();
                    socket.connect(new InetSocketAddress(ip, port), SOCKET_TIMEOUT_MS);
                    outputStream = new OutputStreamWriter(socket.getOutputStream());
                    outputStream.write(data);
                    outputStream.flush();
                    callbackContext.success("Print successful");
                } catch (IOException e) {
                    callbackContext.error("Print failed: " + e.getMessage());
                } finally {
                    closeQuietly(outputStream);
                    closeQuietly(socket);
                }
            }
        });
    }

    private void printHTML(final String ip, final int port, final String htmlContent, final CallbackContext callbackContext) {
        cordova.getThreadPool().execute(new Runnable() {
            public void run() {
                try {
                    // For now, send HTML as-is to printer
                    // In a production implementation, you might want to:
                    // 1. Convert HTML to bitmap on Android side
                    // 2. Convert bitmap to TSPL commands
                    // 3. Send TSPL commands to printer

                    // Current implementation: pass through to print method
                    // This allows the JavaScript side to handle HTML-to-image conversion
                    Socket socket = null;
                    OutputStreamWriter outputStream = null;
                    try {
                        socket = new Socket();
                        socket.connect(new InetSocketAddress(ip, port), SOCKET_TIMEOUT_MS);
                        outputStream = new OutputStreamWriter(socket.getOutputStream());
                        outputStream.write(htmlContent);
                        outputStream.flush();
                        callbackContext.success("HTML print successful");
                    } catch (IOException e) {
                        callbackContext.error("HTML print failed: " + e.getMessage());
                    } finally {
                        closeQuietly(outputStream);
                        closeQuietly(socket);
                    }
                } catch (Exception e) {
                    callbackContext.error("HTML print failed: " + e.getMessage());
                }
            }
        });
    }

    private void testConnection(final String ip, final int port, final CallbackContext callbackContext) {
        cordova.getThreadPool().execute(new Runnable() {
            public void run() {
                Socket socket = null;
                try {
                    socket = new Socket();
                    socket.connect(new InetSocketAddress(ip, port), SOCKET_TIMEOUT_MS);
                    callbackContext.success("Connection successful to " + ip + ":" + port);
                } catch (IOException e) {
                    callbackContext.error("Connection failed: " + e.getMessage());
                } finally {
                    closeQuietly(socket);
                }
            }
        });
    }

    private void closeQuietly(OutputStreamWriter stream) {
        if (stream != null) {
            try {
                stream.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }

    private void closeQuietly(Socket socket) {
        if (socket != null) {
            try {
                socket.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }
}