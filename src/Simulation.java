
public class Simulation {
    private Body[] bodies;

    public Simulation(Body b1, Body b2, Body b3){
       bodies = new Body[] {b1, b2, b3};
    }
//step berechnet für alle 3 Körper die neuen Kräfte und updatet deren Position, Geschwindigkeit usw.
    public void step(double dt, double G){
        for (Body b : bodies) b.resetForce();
        for (int i=0; i<bodies.length; i++) {
            for (int j=i+1; j<bodies.length; j++){
                bodies[i].addForce(bodies[j], G);
                bodies[j].addForce(bodies[i],G);
            }
        }
        for(Body b : bodies) b.update(dt);
    }
    public Body[] getBodies(){
        return bodies;
    }

}
