package practica1a;

/**
 *
 * @author Laura
 */
public class Punto {

    private double x;
    private double y;

    public Punto(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    public double distancia(Punto p){
        return Math.sqrt(Math.pow(this.getX() - p.getX(),2)+Math.pow(this.getY() - p.getY(),2));
    }
    
    public double getX(){
        return x;
    }
        public double getY(){
        return y;
    }

    public void setX(double x){
        this.x=x;
    }
    
    @Override
    public String toString(){
        return "(" + this.x + "," + this.y + ")";
    }
}
