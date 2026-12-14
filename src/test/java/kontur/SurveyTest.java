package kontur;
import static kontur.simulation.Survey.*;

public class SurveyTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    public static void main(String[] args) {
        check(start(0,false)==LOST);
        int n=start(LOST,true);
        for(int i=1;i<=10;i++) {
            check(n==i && running(n));
            check(start(n,true)==n);
            check(advance(n,false)==LOST);
            n=advance(n,true);
        }
        check(n==COMPLETE && !running(n));
        check(advance(n,false)==n && advance(LOST,true)==LOST);
        check(start(n,true)==1);
        System.out.println("Survey OK");
    }
}
