package practica1a;

/**
 *
 * @author Laura
 */
public class Punto {

    private int id;      // número del punto/ciudad tal como aparece en el fichero .tsp
    private double x;
    private double y;

    // Constructor completo: se usa al leer un .tsp o al generar puntos aleatorios
    public Punto(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    // Constructor antiguo (sin id) para no romper el código que ya lo usa; el id queda a 0
    public Punto(double x, double y) {
        this(0, x, y);   // this(...) llama al otro constructor de esta misma clase
    }

    public int getId() {
        return id;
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
