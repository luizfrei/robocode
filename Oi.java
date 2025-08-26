Código do Oi Versão Avançada: 
package Oi;
 
import robocode.*;
import robocode.util.Utils;
 
//import java.awt.Color;
 
public class Oi extends AdvancedRobot {
 
    // Estado do robô
    public enum RobotState { SEARCHING, ATTACKING, EVADING }
    private RobotState currentState = RobotState.SEARCHING;
 
    // Variáveis do inimigo (exemplo)
    private double enemyX = 0;
    private double enemyY = 0;
    private double enemyVelocity = 0;
    private double bulletPower = 1.5;
 
    @Override
    public void run() {
        // Personalização do robô
        // setColors(Color.red, Color.blue, Color.green);
 
        while (true) {
            // Lógica principal da máquina de estados
            switch (currentState) {
                case SEARCHING:
                    setTurnGunRight(360); // Procura inimigos girando o radar
                    break;
 
                case ATTACKING:
                    executarAtaque();
                    break;
 
                case EVADING:
                    executarEvasao();
                    break;
            }
            execute();
        }
    }
 
    private void executarAtaque() {
        // GuessFactor simplificado
        double maxEscapeAngle = Math.asin(enemyVelocity / Rules.getBulletSpeed(bulletPower));
        double guessFactor = (Math.random() * 2 - 1) * maxEscapeAngle;
        double absBearing = absoluteBearing(getX(), getY(), enemyX, enemyY);
 
        // Movimento anti-gravidade simplificado
        double forceX = 1.0 / Math.pow(getWidth() / 2 - getX(), 2);
        double forceY = 1.0 / Math.pow(getHeight() / 2 - getY(), 2);
        double angle = Math.atan2(forceY, forceX);
 
        setAhead(100 * Math.cos(angle));
        setTurnRightRadians(Math.tan(angle));
 
        setTurnGunRightRadians(Utils.normalRelativeAngle(absBearing + guessFactor - getGunHeadingRadians()));
        setFire(bulletPower);
    }
 
    private void executarEvasao() {
        setTurnRight(90);
        setAhead(150);
    }
 
    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        // Armazena informações do inimigo
        double angle = Math.toRadians((getHeading() + e.getBearing()) % 360);
        enemyX = getX() + Math.sin(angle) * e.getDistance();
        enemyY = getY() + Math.cos(angle) * e.getDistance();
        enemyVelocity = e.getVelocity();
 
        // Altera o estado para atacar
        currentState = RobotState.ATTACKING;
    }
 
    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        currentState = RobotState.EVADING;
    }
 
    @Override
    public void onHitWall(HitWallEvent e) {
        back(50);
        turnRight(90);
    }
 
    // Calcula o ângulo absoluto entre dois pontos
    private double absoluteBearing(double x1, double y1, double x2, double y2) {
        return Math.atan2(x2 - x1, y2 - y1);
    }
}
