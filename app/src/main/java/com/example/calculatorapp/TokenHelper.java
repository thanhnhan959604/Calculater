package com.example.calculatorapp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TokenHelper {
    //tao cai set luu ten may cai ham khoa hoc de ti check cho le
    public static final Set<String> SCI_FUNCS = new HashSet<>(
            Arrays.asList("sin", "cos", "tan", "ln", "lg", "sqrt", "log", "log10"));

    //ham nay quan chong ne, cat bieu thuc dai ngoang thanh tung cuc token nho nho de xu li
    public static List<String> tokenize(String expr) {
        List<String> list = new ArrayList<>();
        if (expr == null || expr.isEmpty()) return list; //rong thi tra ve mang rong khoi lam chi het
        int i = 0;

        while (i < expr.length()) {
            char c = expr.charAt(i);

            //neu no la so hoac dau phay thig vet cho bang het cai chuoi so do luon
            if (Character.isDigit(c) || c == ',') {
                int start = i;
                while (i < expr.length() && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == ',')) i++;
                list.add(expr.substring(start, i));
            }
            //nhan dien coi la may cai text chu cai kieu ten ham ko
            else if (c >= 'a' && c <= 'z') {
                int start = i;
                while (i < expr.length() && expr.charAt(i) >= 'a' && expr.charAt(i) <= 'z') i++;
                String funcName = expr.substring(start, i);

                //neu dung la ten ham r va co ngoac don theo sau thi ghep no vo 1 token luon
                if (SCI_FUNCS.contains(funcName) && i < expr.length() && expr.charAt(i) == '(') {
                    list.add(funcName + "(");
                    i++;
                } else {
                    list.add(funcName); //chi co chu thoi k ngoac
                }
            }
            //cho nay de check dau can ne
            else if (c == '\u221a') {
                if (i + 1 < expr.length() && expr.charAt(i + 1) == '(') {
                    list.add("\u221a("); //gom luon dau ngoac cho no chung mang r xoa 1 the cho khoe
                    i += 2;
                } else {
                    list.add("\u221a"); i++;
                }
            }
            //xu li cai cuc cua cai nut 1/x bam tren man hinh do
            else if (c == '1' && i + 2 < expr.length() && expr.charAt(i + 1) == '/' && expr.charAt(i + 2) == '(') {
                list.add("1/("); i += 3;
            }
            //may toan tu khac con lai cho vao tung token rieng le nhe
            else {
                list.add(String.valueOf(c)); i++;
            }
        }
        return list; //tra ve cai mang cat vun ra roi do
    }

    //tinh vi tri tren text di tu dau den token hien tai de boi mau cho do lech
    public static int tokenStartPos(List<String> toks, int tokenIdx) {
        int pos = 0;
        for (int i = 0; i < tokenIdx && i < toks.size(); i++) pos += toks.get(i).length();
        return pos;
    }

    //check nhanh the nay cho ngta do phai phien phuc
    public static boolean isOperatorToken(String t) {
        if (t == null || t.length() != 1) return false;
        char c = t.charAt(0);
        return c == '+' || c == '−' || c == '×' || c == '÷'; //xem co phai la may dau phep tinh ko nha
    }

    //check cai nay co phai 100 phan tram la the loai so hoac phay thap phan ko do
    public static boolean isNumberToken(String t) {
        if (t == null || t.isEmpty()) return false;
        for (char c : t.toCharArray()) if (!Character.isDigit(c) && c != ',') return false;
        return true;
    }

    //ham nay hay ne xoa 1 phat thong minh
    public static String smartDelete(String expr) {
        if (expr.isEmpty()) return expr; //rong la k xoa gi ca

        //tao cai mang gom may the loai ma bam nut del phat la xoa nguyen block lun
        String[] atoms = {"sin(", "cos(", "tan(", "asin(", "acos(", "atan(", "ln(", "lg(", "log(", "log10(", "sqrt(", "\u221a(", "1/("};

        for (String tok : atoms) {
            //neu cuoi cai chuoi input ma giong voi doan atoms nao thi xoa do dai tg ung cmnluon
            if (expr.endsWith(tok)) return expr.substring(0, expr.length() - tok.length());
        }

        //k trung block nao thi xoa 1 ki tu thong thuong xun
        return expr.substring(0, expr.length() - 1);
    }
}