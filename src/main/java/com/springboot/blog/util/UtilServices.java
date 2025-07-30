package com.springboot.blog.util;

import org.apache.logging.log4j.Logger;

public class UtilServices {
    public static void programLog(Logger logger, LogTypes type, String method, PrintTypes printType, String message) {
        switch (type) {
            case INFO -> logger.info(method + " [" + printType + "]: " + message);
            case WARN -> logger.warn(method + " [" + printType + "]: " + message);
            case ERROR -> logger.error(method + " [" + printType + "]: " + message);
        }
    }
}

