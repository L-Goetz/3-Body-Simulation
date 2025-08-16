import java.util.Vector;
//Hilfsklasse, um die Positionen, die Geschwindigkeiten, die Kräfte usw. mithilfe von Vektoren darstellen zu können
public class Vector2D {
    public double x;
    public double y;

    public Vector2D(double x, double y){
        this.x = x;
        this.y = y;
    }
    public Vector2D add(Vector2D other){
        double newX = other.x + this.x;
        double newY = other.y + this.y;
        return new Vector2D(newX, newY);
    }
    public Vector2D scale(double factor) {
        double newX = this.x * factor;
        double newY = this.y * factor;
        return new Vector2D(newX, newY);
    }
    public double magnitude(){
        return Math.sqrt(x*x+y*y);
    }
    public Vector2D normalize(){
        double mag = magnitude();
        if(mag==0){
            return new Vector2D(0,0);
        }
        return new Vector2D(x / mag, y / mag);
    }
}
