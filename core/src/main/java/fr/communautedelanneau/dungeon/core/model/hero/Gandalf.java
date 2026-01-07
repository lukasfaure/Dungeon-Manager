package fr.communautedelanneau.dungeon.core.model.hero;


public class Gandalf extends Hero{

    public Gandalf(){
        super(150);
    }

    @Override
    public int attack() {
        return 100;
    }

    @Override
    public void applyDamage(int damage) {
        setHp(Math.max(0, getHp() - (int)(damage*0.7)));
    }

    @Override
    public String type(){
        return "gandalf";
    }
    
}