public class BadClass {

    public static void main(String[] args) {
        createException();
    }

    private static void createException() {
        int suspect = 0;

        try{
            var array = new int[4];

            for (; suspect < 5; suspect++) {
                array[suspect] = suspect;
            }
        } catch (Exception e) {
            var guilty = String.valueOf(suspect);
            MailExceptionSender sender = new MailExceptionSender(e,guilty,"BadClass");

            int attempt = 3;
            while(!sender.sendException()){
                attempt--;
                System.out.println(attempt);
                if(attempt == 0) {
                    break;
                }
            }
        }
    }
}
