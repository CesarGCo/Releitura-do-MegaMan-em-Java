package com.gamestudio.elements;

import com.gamestudio.effect.Animation;
import com.gamestudio.manager.DataLoader;
import com.gamestudio.state.GameState;

import javax.sound.sampled.Clip;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;

// A classe abaixo represena o poder de sombra do Mega man
// Logo,todas os métodos e atributos são idênticos à classe MegaMan
public class ShadowMegaMan extends MegaMan {

    private final Animation shadowRunForwardAnim, shadowRunBackAnim, shadowRunShootingForwardAnim, shadowRunShootingBackAnim;
    private final Animation shadowIdleForwardAnim, shadowIdleBackAnim, shadowIdleShootingForwardAnim, shadowIdleShootingBackAnim;
    private final Animation shadowFlyForwardAnim, shadowFlyBackAnim, shadowFlyShootingForwardAnim, shadowFlyShootingBackAnim;
    private final Animation shadowBehurtForwardAnim, shadowBehurtBackAnim;
    private boolean isShooting = false;
    private final Image face;
    private final ArrayList<Image> lifeBar;
    private final Clip hurtingSound;
    private final Clip shooting1;
    private long lastShootingTime;

    public ShadowMegaMan(int x, int y, GameState gameState) {
        super(x, y, gameState);
        this.lifeBar = new ArrayList<>();

        shooting1 = DataLoader.getInstance().getSound("Fire_shoot");
        hurtingSound = DataLoader.getInstance().getSound("Mega_man_hit");
        shadowRunForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_running");
        shadowRunBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_running");
        shadowRunForwardAnim.flipAllImage();

        shadowIdleForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_idle");
        shadowIdleBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_idle");
        shadowIdleForwardAnim.flipAllImage();

        shadowFlyForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_jump");
        shadowFlyForwardAnim.setIsRepeated(false);
        shadowFlyBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_jump");
        shadowFlyForwardAnim.setIsRepeated(false);
        shadowFlyForwardAnim.flipAllImage();

        shadowBehurtForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_hurt");
        shadowBehurtBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_hurt");
        shadowBehurtForwardAnim.flipAllImage();

        shadowIdleShootingForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting");
        shadowIdleShootingBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting");
        shadowIdleShootingForwardAnim.flipAllImage();

        shadowRunShootingForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting_running");
        shadowRunShootingBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting_running");
        shadowRunShootingForwardAnim.flipAllImage();

        shadowFlyShootingForwardAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting_jumping");
        shadowFlyShootingBackAnim = DataLoader.getInstance().getAnimation("shadow_mega_man_shooting_jumping");
        shadowFlyShootingForwardAnim.flipAllImage();

        setDeathAnimation(DataLoader.getInstance().getAnimation("mega_man_death"));

        for(int i = 1; i < 30; i++){
            lifeBar.addFirst(DataLoader.getInstance().getFrameImage("life_bar" + i).getImage());
        }

        this.face = DataLoader.getInstance().getFrameImage("shadow_mega_man_face").getImage();
    }

    @Override
    public void draw(Graphics2D g2d) {
        if (getIsExploding()) {
            drawDeathAnimation(g2d);
            return;
        }
        switch (getCurrentState()) {
            case ALIVE:
                if (!getIsInvencible()) {
                    if (getIsJumping()) {
                        if (getDirection() == RIGHT) {
                            shadowFlyForwardAnim.Update(System.nanoTime());
                            if (isShooting) {
                                shadowFlyShootingForwardAnim.setCurrentFrame(shadowFlyForwardAnim.getCurrentFrame());
                                shadowFlyShootingForwardAnim.draw((int) (getPosX() - getGameState().camera.getPosX()) + 10, (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                            } else {
                                shadowFlyForwardAnim.draw((int) (getPosX() - getGameState().camera.getPosX()), (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                            }
                        } else {
                            shadowFlyBackAnim.Update(System.nanoTime());
                            if (isShooting) {
                                shadowFlyShootingBackAnim.setCurrentFrame(shadowFlyBackAnim.getCurrentFrame());
                                shadowFlyShootingBackAnim.draw((int) (getPosX() - getGameState().camera.getPosX()) - 10, (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                            } else {
                                shadowFlyBackAnim.draw((int) (getPosX() - getGameState().camera.getPosX()), (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                            }
                        }
                    } else {
                        if (getSpeedX() > 0) {
                            setFireRunFowardAnimation(g2d, shadowRunForwardAnim, shadowRunShootingForwardAnim);
                        } else if (getSpeedX() < 0) {
                            setFireRunFowardAnimation(g2d, shadowRunBackAnim, shadowRunShootingBackAnim);
                        } else {
                            if (getDirection() == RIGHT) {
                                setFireIdleShootingAnimation(g2d, shadowIdleShootingForwardAnim, shadowIdleForwardAnim);
                            } else {
                                setFireIdleShootingAnimation(g2d, shadowIdleShootingBackAnim, shadowIdleBackAnim);
                            }
                        }
                    }
                } else {
                    if (getDirection() == RIGHT) {
                        shadowBehurtForwardAnim.Update(System.nanoTime());
                        shadowBehurtForwardAnim.draw((int) (getPosX() - getGameState().camera.getPosX()), (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                    } else {
                        shadowBehurtBackAnim.Update(System.nanoTime());
                        shadowBehurtBackAnim.draw((int) (getPosX() - getGameState().camera.getPosX()), (int) (getPosY() - getGameState().camera.getPosY()), g2d);
                    }
                }
                break;
            case BEHURT:
                hurtingSound.setFramePosition(0); 
                hurtingSound.start();
                setIsInvencible(true);
                Timer timer = new Timer(500, (ActionEvent e) -> { 
                    setIsInvencible(false);
                    ((Timer) e.getSource()).stop();
                });
                timer.setRepeats(false);
                timer.start();
                break;
            default:
                break;
        }
        drawFireLifeBar(g2d);
    }

    public void drawFireLifeBar(Graphics2D g2d) {
        g2d.drawImage(face, 8, 10, null);
        g2d.drawImage(lifeBar.get(Math.max(getAmountLife()-1, 0)),10, 25, null);
    }

    @Override
    public void update() {
        super.update();
        if (isShooting) {
            if (System.nanoTime() - lastShootingTime > 900 * 200000) {

                isShooting = false;
            }
        }
    }

    void setFireRunFowardAnimation(Graphics2D g2d, Animation shadowrunForwardAnim, Animation shadowrunShootingForwarAnim) {
        shadowrunForwardAnim.Update(System.nanoTime());
        if (isShooting) {
            shadowrunShootingForwarAnim.setCurrentFrame(shadowrunForwardAnim.getCurrentFrame() - 1);
            shadowrunShootingForwarAnim.draw((int)(getPosX() - getGameState().camera.getPosX()), (int)( getPosY() - getGameState().camera.getPosY()), g2d);
        } else
            shadowrunForwardAnim.draw((int)(getPosX() - getGameState().camera.getPosX()), (int)( getPosY() - getGameState().camera.getPosY()), g2d);
        if (shadowrunForwardAnim.getCurrentFrame() == 1) shadowrunForwardAnim.setIgnoreFrame(0);
    }

    void setFireIdleShootingAnimation(Graphics2D g2d, Animation shadowidleShootingForwardAnim, Animation shadowidleForwardAnim) {
        if (isShooting) {
            shadowidleShootingForwardAnim.Update(System.nanoTime());
            shadowidleShootingForwardAnim.draw((int)(getPosX() - getGameState().camera.getPosX()), (int)(getPosY() - getGameState().camera.getPosY()), g2d);
        } else {
            shadowidleForwardAnim.Update(System.nanoTime());
            shadowidleForwardAnim.draw((int)(getPosX() - getGameState().camera.getPosX()), (int)(getPosY() - getGameState().camera.getPosY()), g2d);
        }
    }
    @Override
    public void attack() {
        if (!isShooting) {
            if(shooting1.isRunning()) {
                shooting1.stop();
            } else {
                shooting1.setFramePosition(0);
                shooting1.start();
            }
            Projectile projectile = new ShadowMegaManBullet(getPosX(), getPosY(), getGameState());
            if (getDirection() == LEFT) {
                projectile.setSpeedX(-6);
                projectile.setPosX(projectile.getPosX() - 10);
                if (getSpeedX() != 0 && getSpeedY() == 0) {
                    projectile.setPosX(projectile.getPosX() - 6);
                    projectile.setPosY(projectile.getPosY());
                }
            } else {
                projectile.setSpeedX(6);
                projectile.setPosX(projectile.getPosX() + 8);
                if (getSpeedX() != 0 && getSpeedY() == 0) {
                    projectile.setPosX(projectile.getPosX() + 6);
                    projectile.setPosY(projectile.getPosY());
                }
            }
            if (getIsJumping())
                projectile.setPosY(projectile.getPosY() - 4);

            projectile.setTeamType(getTeamType());
            getGameState().projectileManager.addObject(projectile);

            this.lastShootingTime = System.nanoTime();
            this.isShooting = true;
        }
    }
}
