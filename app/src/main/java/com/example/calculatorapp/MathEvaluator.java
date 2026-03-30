package com.example.calculatorapp;

public class MathEvaluator {

    public static String evaluate(String formula, boolean isRadian) {
        if (formula == null || formula.isEmpty()) return ""; // check rong de khoi bi crash app ne
        try {
            // thay the may cai ki tu hien thi dac biet thanh toan tu de code java no doc dc
            String str = formula.replace("×", "*").replace("÷", "/")
                    .replace("−", "-").replace(",", ".")
                    .replace("\u03c0", String.valueOf(Math.PI))
                    .replace("lg", "log10").replace("ln", "log")
                    .replace("\u221a", "sqrt");

            // dien so e vao, dung regex de ko bi nham chu e trong may cai ten ham
            str = str.replaceAll("(?<![a-z])e(?![a-z0-9])", String.valueOf(Math.E));

            if (str.isEmpty()) return "";
            // neu ma ket thuc bang may cai dau dang do thig bo cai dau do di r tinh tiep phan truoc
            if (str.matches(".*[+\\-*/^]$")) return evalComplete(str.substring(0, str.length() - 1), isRadian);
            if (str.endsWith("(")) return "";

            // dem so luong ngoac mo vs ngoac dong de bu đap vao cho du
            int open = 0;
            for (char c : str.toCharArray()) {
                if (c == '(') open++;
                else if (c == ')') open--;
            }
            if (open < 0) return "Lỗi"; // ngoac dong nhieu hon mo la vo li luon nhe

            StringBuilder sb = new StringBuilder(str);
            // thieu bao nhiu ngoac dong thi tu dong noi vao duoi bieu thuc cho no day du nha
            for (int i = 0; i < open; i++) sb.append(')');

            return evalComplete(sb.toString(), isRadian); // truyen bieu thuc hoan chinh vao xuli tiep
        } catch (Exception e) {
            return "Lỗi"; // vo day la bat dc loi kieu dinh dang hay cu phap ne
        }
    }

    private static String evalComplete(String str, boolean isRadian) {
        if (str.isEmpty()) return "";
        try {
            double result = eval(str, isRadian); // di vao ham chinh de tinh toan roi lay ket qua

            // neu ra NaN hoac la vo cuc thi tra ve loi luon ko hien dc len man hinh
            if (Double.isNaN(result) || Double.isInfinite(result)) return "Lỗi";

            // neu no la so nguyen hoan toan va chua qua lon thi ep sang long de bo cai dau phay kieu .0 di
            if (result == Math.floor(result) && Math.abs(result) < 1e15) return String.valueOf((long) result);

            // fomat format lai chuoi cho ngan gon k bi so dang khoa hoc dai ngoang E10
            String s = String.format("%.10g", result);
            if (s.contains(".")) {
                s = s.replaceAll("0+$", ""); // cat bo may so 0 vo nghia o duoi dit ch k co gia tri ma ton dien tich
                s = s.replaceAll("\\.$", ""); // neu con du dung 1 dau cham o duoi cung thi cat luon
            }
            return s;
        } catch (Exception e) {
            return "Lỗi";
        }
    }

    private static double eval(final String str, final boolean isRadian) {
        // tao nguyen 1 cai ojcect vo danh de xai de quy cho viec phan tich tinh bieu thuc toan hoc ne
        return new Object() {
            int pos = -1, ch;

            // dich chuyen con tro doc chuoi sang ki tu tiep theo
            void nextChar() { ch = (++pos < str.length()) ? str.charAt(pos) : -1; }

            // ham nay de an ki tu vao, dong thoi bo qua may cai khoang trang cach nhau
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpr();
                while (ch == ' ') nextChar();
                if (pos < str.length()) throw new RuntimeException("Lỗi"); // neu con du ki tu thi quăng loi ra
                return x;
            }

            // xu li dau cong vs tru, do thu tu uu tien 2 thang nay thap nhat nen nam ngoai cung nha
            double parseExpr() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            // xu li dau nhan va chia hay dau phan tram ne
            double parseTerm() {
                double x = parsePower();
                for (;;) {
                    if (eat('*')) x *= parsePower();
                    else if (eat('/')) {
                        double d = parsePower();
                        if (d == 0) throw new ArithmeticException(); // chia cho ko la toang chet luon the nen bat loi ngay va luon
                        x /= d;
                    } else if (eat('%')) x /= 100;
                    else return x;
                }
            }

            // xu li dau mu luy thua va phep giai thua o day do muc do uu tien no cao hon
            double parsePower() {
                double x = parseUnary();
                if (eat('^')) x = Math.pow(x, parsePower());
                while (eat('!')) { x = factorial((int) x); } // de v cho phep lap lai tinh giai thua nhieu lan kieu 3!!! lun
                return x;
            }

            // xu li dau am hoac dau duong nam don le 1 minh o trc 1 so do
            double parseUnary() {
                if (eat('+')) return parseUnary();
                if (eat('-')) return -parseUnary();
                return parseAtom();
            }

            // cai ham boc tach chi tiet cho thanh phan nho nhat trong 1 block tinh toan
            double parseAtom() {
                double x; int start = this.pos;
                if (eat('(')) {
                    x = parseExpr(); eat(')'); // neu la ngoac mo thi xai de qui goi nguoc lai len tren r lay ket qua x
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    // truot toi r cat ki tu lai de parse ra thanh so thap phan kieu double
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(start, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    // cho nay nhan biet ki tu chu ten may cai ham toan hoc r tinh tuy the thoi
                    while ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9' && this.pos > start)) nextChar();
                    String name = str.substring(start, this.pos);
                    if (name.equals("pi")) return Math.PI;
                    if (name.equals("e")) return Math.E;
                    if (!eat('(')) throw new RuntimeException(); // thieu ngoac o ten ham thi nem luon exeption ra
                    x = parseExpr(); eat(')');

                    // neu dang bat mode la deg thig cover ve radian roi moi cho java tinh nhe
                    double angleRad = isRadian ? x : Math.toRadians(x);
                    switch (name) {
                        case "sqrt": x = Math.sqrt(x); break;
                        case "sin": x = Math.sin(angleRad); break;
                        case "cos": x = Math.cos(angleRad); break;
                        case "tan": x = Math.tan(angleRad); break;
                        case "asin": x = isRadian ? Math.asin(x) : Math.toDegrees(Math.asin(x)); break;
                        case "acos": x = isRadian ? Math.acos(x) : Math.toDegrees(Math.acos(x)); break;
                        case "atan": x = isRadian ? Math.atan(x) : Math.toDegrees(Math.atan(x)); break;
                        case "log10": x = Math.log10(x); break;
                        case "log": x = Math.log(x); break;
                        default: throw new RuntimeException();
                    }
                } else throw new RuntimeException(); // ko roi vao the loai nao phia tren thi chac chan do ng dung go loi r, bao ho thoi
                return x;
            }

            // ham tu code viet tay cho may cai giai thua can truyen n vao
            double factorial(int n) {
                // n ma lon hon 20 la tra ve nguyen tran cmn so cua kieu double r nen khoa lai thoi cho chac
                if (n < 0 || n > 20) throw new ArithmeticException();
                double f = 1;
                for (int i = 2; i <= n; i++) f *= i;
                return f;
            }
        }.parse(); // khoi tao object o tren cung roi tuc la goi ham parse cho no chay leen 1 the luon do nha
    }
}