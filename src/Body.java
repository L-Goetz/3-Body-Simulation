import java.util.Vector;

public class Body {
    private Vector2D position;
    private Vector2D velocity;
    private final double mass;
    private Vector2D force;

//spezialisierter Body Konstruktor.Ein Body-Objekt hat eine Masse, eine Geschwindigkeit, eine Position und zu beginn ein Kraftvektor von (0 0)
    public Body(Vector2D position, Vector2D velocity, double mass) {
        this.position = position;
        this.velocity = velocity;
        this.mass = mass;
        this.force = new Vector2D(0,0);
    }

    public Vector2D getPosition() {
        return this.position;
    }
    public double getMass(){
        return this.mass;
    }

    public void resetForce(){
        this.force = new Vector2D(0,0);
    }
//addForce berechnet den neuen Force Vektor für einen Körper, auf den ein anderer Körper wirkt
    public void addForce(Body other, double G){

        //Berechne erst die Entfernung der beiden Körper
        Vector2D diff = new Vector2D(other.position.x - this.position.x, other.position.y - this.position.y);
        double distance = diff.magnitude();

        //Berechne dann mithilfe der Formel F = G * (m_1 * m_2)/r² die Kraft und skaliere den Normalisierten diff Vektor mir F.
        //Addiere anschließend den entstandenen Vektor Fvec auf den bisherigen Force Vektor
        //Um das Motto "One rule changes everything" zu erfüllen, haben wir die Formel zu F = G * (m_1 - m_2)/r² geändert.
        //Dadurch können sich zwei Körper auch abstoßen, wenn m_1<m_2, was zu spannenderen Flugbahnen führt
        double F = G * ((other.mass * this.mass) / (distance * distance));
        Vector2D Fvec = diff.normalize().scale(F);
        force = force.add(Fvec);
        }

// update updatet die Position der Körpers, die Geschwindigkeit und berechnet die Beschleunigung
    //hier findet die Euler Integration statt
    public void update(double dt){
        Vector2D acceleration = force.scale(1.0/mass);
        velocity = velocity.add(acceleration.scale(dt));
        position = position.add(velocity.scale(dt));
    }
}




