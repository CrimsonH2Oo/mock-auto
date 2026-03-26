// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
//All auton but drivetrain worksss
package frc.robot;

import com.revrobotics.RelativeEncoder;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.SparkLowLevel.MotorType;

import edu.wpi.first.cameraserver.CameraServer;
import edu.wpi.first.cscore.UsbCamera;
import edu.wpi.first.wpilibj.Joystick;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;

import frc.robot.Robot.DefaultAutonomousState;

import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;

import edu.wpi.first.wpilibj.DoubleSolenoid.Value;
import edu.wpi.first.wpilibj.PneumaticsModuleType;
import edu.wpi.first.wpilibj.Compressor;
import edu.wpi.first.wpilibj.DoubleSolenoid;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
 // private static final String kDefaultAuto = "Default";
  //private static final String kCustomAuto = "My Auto";
  private String m_autoSelected;
  private final SendableChooser<String> m_chooser = new SendableChooser<>();
  private double targetPositionforward;
  private double targetPositionrotaterev;
  private double targetPositionback;
Timer timer = new Timer();
 


  //Drivetrain
  SparkMax leftdrive1 = new SparkMax(1,MotorType.kBrushless);
  //SparkMax leftdrive2 = new SparkMax(2, MotorType.kBrushless);
  SparkMax rightdrive1 = new SparkMax(3, MotorType.kBrushless);
  //SparkMax rightdrive2 = new SparkMax(4, MotorType.kBrushless);
  RelativeEncoder rightEncoder = rightdrive1.getEncoder();
  RelativeEncoder leftEncoder = leftdrive1.getEncoder();
  DifferentialDrive drive = new DifferentialDrive(leftdrive1, rightdrive1);

  //Climber motors
  /*SparkMax shoot1 = new SparkMax(5, MotorType.kBrushless);
  SparkMax shoot2 = new SparkMax(6, MotorType.kBrushless);*/

  //joysticks
  Joystick drivestick = new Joystick(0);
  Joystick opstick = new Joystick(1);
  
  //camera
  UsbCamera camera = CameraServer.startAutomaticCapture();
  //Pneumatics
  DoubleSolenoid climbpiston1 = new DoubleSolenoid(PneumaticsModuleType.CTREPCM, 0, 1);
  DoubleSolenoid climbpiston2 = new DoubleSolenoid(PneumaticsModuleType.CTREPCM, 2, 3);
  DoubleSolenoid extendpiston1 = new DoubleSolenoid(PneumaticsModuleType.CTREPCM, 4, 5);
  DoubleSolenoid extendpiston2 = new DoubleSolenoid(PneumaticsModuleType.CTREPCM, 6, 7); 
  Compressor comp = new Compressor(PneumaticsModuleType.CTREPCM);
  /**
   * This function is run when the robot is first started up and should be used for any
   * initialization code.
   */
  public Robot() {
    //rightdrive1.setInverted(true); 
    m_chooser.setDefaultOption("Default Auto", "Default");
    m_chooser.addOption("Shoot Fuel", "Shoot");
    SmartDashboard.putData("Auto choices", m_chooser);
  }
   
  @Override
public void robotInit() {
  climbpiston1.set(Value.kReverse);
  climbpiston2.set(Value.kReverse);
  extendpiston1.set(Value.kReverse);
  extendpiston2.set(Value.kReverse);
}
  /**
   * This function is called every 20 ms, no matter the mode. Use this for items like diagnostics
   * that you want ran during disabled, autonomous, teleoperated and test.
   *
   * <p>This runs after the mode specific periodic functions, but before LiveWindow and
   * SmartDashboard integrated updating.
   */
  @Override
  public void robotPeriodic() {
     SmartDashboard.getBoolean("Camera", camera.isConnected());
    camera.setResolution(1080,720);
    camera.setFPS(30);
    camera.setBrightness(20);
  }
  

  /**
   * This autonomous (along with the chooser code above) shows how to select between different
   * autonomous modes using the dashboard. The sendable chooser code works with the Java
   * SmartDashboard. If you prefer the LabVIEW Dashboard, remove all of the chooser code and
   * uncomment the getString line to get the auto name from the text box below the Gyro
   *
   * <p>You can add additional auto modes by adding additional comparisons to the switch structure
   * below with additional strings. If using the SendableChooser make sure to add them to the
   * chooser code above as well.
   */
   private DefaultAutonomousState currentState;
  @Override
  public void autonomousInit() {
   /*  climbpiston1.set(Value.kReverse);
    climbpiston2.set(Value.kReverse);
    extendpiston1.set(Value.kReverse);
    extendpiston2.set(Value.kReverse);*/
    //m_autoSelected = m_chooser.getSelected();
    // m_autoSelected = SmartDashboard.getString("Auto Selector", kDefaultAuto);
    System.out.println("Auto selected: " + m_autoSelected);
    currentState = DefaultAutonomousState.MOVE_FOWARD;
    timer.start();
    timer.reset();
    targetPositionforward = 16; //shoot for 5 seconds
    targetPositionrotaterev= 14; //doughtnut
    targetPositionback = 30;
    rightEncoder.setPosition(0);
    leftEncoder.setPosition(0);
    rightdrive1.setInverted(true);
  }

  enum DefaultAutonomousState {
    MOVE_FOWARD,
    ROTATE,
    MOVE_BACKWARDS,
    EXTEND_EXTENDERS,
    /*EXTEND_EXTENDERS,
    RETRACT_CLIMB,
    RETRACT_EXTENDERS,*/
    WAIT_FOR_TELEOP,
  }

  /** This function is called periodically during autonomous. */
  @Override
  public void autonomousPeriodic() {
    switch (currentState) {
    case MOVE_FOWARD:
   if(Math.abs(rightEncoder.getPosition()) < targetPositionforward) {
    drive.arcadeDrive(0.25, 0);
    System.out.println("Left: " + leftEncoder.getPosition() + " Right: " + rightEncoder.getPosition());
    } else {
      timer.reset();
    drive.arcadeDrive(0, 0);  // Stop
    currentState = DefaultAutonomousState.ROTATE;
    }
    break; //works amazing

 case ROTATE:
  if (!timer.hasElapsed(2) || Math.abs(rightEncoder.getPosition()) < targetPositionrotaterev) {
    drive.arcadeDrive(0, -0.25);  
    System.out.println("Left: " + leftEncoder.getPosition() + " Right: " + rightEncoder.getPosition());
  } else {
    drive.arcadeDrive(0, 0);  // Stop
    timer.reset();
    currentState = DefaultAutonomousState.WAIT_FOR_TELEOP;
  }
  break;

       /*case ROTATE:
      if (Math.abs(rightEncoder.getPosition()) < targetPositionrotaterev) {
        drive.arcadeDrive(0, -0.25);  
        System.out.println("Left: " + leftEncoder.getPosition() + " Right: " + rightEncoder.getPosition());
      } else {
        drive.arcadeDrive(0, 0);  // Stop
        timer.reset();
        currentState = DefaultAutonomousState.MOVE_BACKWARDS;
      }
        break;*/
   
      
     /*case MOVE_BACKWARDS:
      if(Math.abs(rightEncoder.getPosition()) < targetPosition) {  
        drive.arcadeDrive(0, -.4);  
        System.out.println("Left: " + leftEncoder.getPosition() + " Right: " + rightEncoder.getPosition());
      } else {
        drive.arcadeDrive(0, 0);  // Stop
        timer.reset();
        currentState = DefaultAutonomousState.EXTEND_EXTENDERS;
      }
        break;*/


       /*case MOVE_BACKWARDS:
        if(Math.abs(rightEncoder.getPosition()) < targetPositionback) {  
          drive.arcadeDrive(-0.25, 0);  
          System.out.println("Left: " + leftEncoder.getPosition() + " Right: " + rightEncoder.getPosition());
        } else {
          drive.arcadeDrive(0, 0);  // Stop
          timer.reset();
          currentState = DefaultAutonomousState.WAIT_FOR_TELEOP;
        }
          break;*/
 
     
      /*case EXTEND_EXTENDERS:
      if (!timer.hasElapsed(2)) {
        extendpiston1.set(Value.kForward);
        extendpiston2.set(Value.kForward);
        drive.arcadeDrive(0, 0);
      } else {
        timer.reset();
        currentState = DefaultAutonomousState.RETRACT_CLIMB;
      }
        break;
        
   case RETRACT_CLIMB:
  if (!timer.hasElapsed(2)){
    climbpiston1.set(Value.kReverse);
    climbpiston2.set(Value.kReverse);
    drive.arcadeDrive(0, 0);
  } else {
    timer.reset();
    currentState  = DefaultAutonomousState.RETRACT_EXTENDERS;
  }
   break;
   
  case RETRACT_EXTENDERS:
   if (!timer.hasElapsed(2)){
    extendpiston1.set(Value.kReverse);
    extendpiston2.set(Value.kReverse);
    drive.arcadeDrive(0, 0);
   } else {
    timer.reset();
    currentState  = DefaultAutonomousState.WAIT_FOR_TELEOP;
  }
  break;*/

  case WAIT_FOR_TELEOP:
   drive.arcadeDrive(0, 0);  // Continuously send stop command for motor safety
     break;
  }
}
  
  /** This function is called once when teleop is enabled. */
  @Override
  public void teleopInit() {
    rightdrive1.setInverted(false);
  }

  /** This function is called periodically during operator control. */
  @Override
  public void teleopPeriodic() {
    drive.arcadeDrive(drivestick.getX()*.6, drivestick.getY()*.6);
    //intake
   /* *if (opstick.getRawButtonPressed(1)){
      shoot1.set(.5);
      shoot2.set(.5);
    }
    if (opstick.getRawButtonReleased(1)){
      shoot1.set(0);
      shoot2.set(0);
    }
    //teamfeed
    if (opstick.getRawButtonPressed(7)){
      shoot1.set(-.5);
      shoot2.set(-.5);
    }
    if (opstick.getRawButtonReleased(7)){
      shoot1.set(0);
      shoot2.set(0);
    }
    //shooting
    if(opstick.getRawButtonPressed(2)){
      shoot1.set(-.8);
      shoot2.set(.82);
    }
     if(opstick.getRawButtonReleased(2)){
      shoot1.set(0);
      shoot2.set(0);
     }
     //pneumatics buttons 
      if (opstick.getRawButtonPressed(3)){
      climbpiston1.set(Value.kForward);
      climbpiston2.set(Value.kForward);
      }
    if (opstick.getRawButtonPressed(4)){
    extendpiston1.set(Value.kForward);
    extendpiston2.set(Value.kForward);
    }
    if (opstick.getRawButtonPressed(5)){
    climbpiston1.set(Value.kReverse);
    climbpiston2.set(Value.kReverse);
  }
    if (opstick.getRawButtonPressed(6)){
    extendpiston1.set(Value.kReverse);
    extendpiston2.set(Value.kReverse);
    }*/
  }

  /** This function is called once when the robot is disabled. */
  @Override
  public void disabledInit() {}

  /** This function is called periodically when disabled. */
  @Override
  public void disabledPeriodic() {}

  /** This function is called once when test mode is enabled. */
  @Override
  public void testInit() {}

  /** This function is called periodically during test mode. */
  @Override
  public void testPeriodic() {}

  /** This function is called once when the robot is first started up. */
  @Override
  public void simulationInit() {}

  /** This function is called periodically whilst in simulation. */
  @Override
  public void simulationPeriodic() {}
}
