import message.ExceptionMessage;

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
            ExceptionMessage message = new ExceptionMessage(e,guilty,BadClass.class.getName());

            int attempt = 3;
            while(!message.send()){
                attempt--;

                if(attempt == 0) {
                    break;
                }
            }
        }
    }
}
