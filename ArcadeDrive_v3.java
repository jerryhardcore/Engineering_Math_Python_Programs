//Γ' Πληροφορική, ΕΠΑΛ Μεσσήνης 
//Γεράσιμος Χριστοφύλλης 

//Έργο: πρόγραμμα λειτουργίας για Teleop iterative OpMode
//(επαναληπτικό χειροκίνητο operation mode), 3η έκδοση.

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp()
public class ArcadeDrive_v3 extends OpMode {
    private final TwoWheelDrive motorObj = new TwoWheelDrive();
	private final Manipulator manipulatorObj = new Manipulator();

    @Override
    public void init() {
        motorObj.initDrive(hardwareMap);
		motorObj.initIMU(hardwareMap);
		manipulatorObj.initManipulator(hardwareMap);
		
        telemetry.addLine("INITIALIZING");
		telemetryMethodINIT(motorObj.savedTime, motorObj.localLeftPower, motorObj.localRightPower);
        telemetry.update(); 
    }

	@Override
	public void init_loop() {
		telemetry.addLine("PreStart");
		telemetryMethodINIT(motorObj.savedTime, motorObj.localLeftPower, motorObj.localRightPower);
		telemetry.update(); 
	}

    @Override
    public void start() {
        telemetry.addLine("START");
		telemetryMethodINIT(motorObj.savedTime, motorObj.localLeftPower, motorObj.localRightPower);
		telemetry.update();

		motorObj.leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
		motorObj.rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
		manipulatorObj.manipulatorMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

		motorObj.stopwatch.reset();
		motorObj.lastRuntime = getRuntime();
		
		motorObj.prevStickAngle = 0.0;
    }

    @Override
    public void loop() {
		motorObj.currentRuntime = getRuntime();
		
        double spin = gamepad1.left_stick_x;
        double throttle = -gamepad1.left_stick_y;
		double catchThrow = -gamepad1.right_stick_y;

        motorObj.drive(throttle, spin);
        motorObj.telemetryMethod(motorObj.localThrottle, motorObj.localSpin, motorObj.leftPower, motorObj.rightPower, telemetry);
		
		manipulatorObj.activate(catchThrow);
		manipulatorObj.activateTelemetry(manipulatorObj.localCatchThrow, telemetry);
    }

    @Override
    public void stop() {
        telemetry.addLine("STOP");
		telemetry.update();

		motorObj.leftMotor.setPower(0.0);
		motorObj.rightMotor.setPower(0.0);
		manipulatorObj.manipulatorMotor.setPower(0.0);

		motorObj.leftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		motorObj.rightMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
		manipulatorObj.manipulatorMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        
		motorObj.leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		motorObj.rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
		manipulatorObj.manipulatorMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void telemetryMethodINIT(double savedTime, double localLeftPower, double localRightPower) {
		telemetry.addLine("Diagnostics:");
		
		telemetry.addData("Last Stopped Time", motorObj.savedTime);
		
		telemetry.addLine("Last Logic Power:")
			.addData("Left", motorObj.localLeftPower)
			.addData("Right", motorObj.localRightPower)
			.addData("Ball", manipulatorObj.localBallPower);
			
		telemetry.addLine("Motor Reset State:")
			.addData("Left", motorObj.leftMotor.getCurrentPosition())
			.addData("Right", motorObj.rightMotor.getCurrentPosition())
			.addData("Ball", manipulatorObj.manipulatorMotor.getCurrentPosition());
			
		telemetry.addLine("Motor Break State:")
			.addData("Left", motorObj.leftMotor.getZeroPowerBehavior())
			.addData("Right", motorObj.rightMotor.getZeroPowerBehavior())
			.addData("Ball", manipulatorObj.manipulatorMotor.getZeroPowerBehavior());
		
		Object batteryVoltValue;
		try {
			batteryVoltValue = String.format("%.2f V", hardwareMap.voltageSensor.iterator().next().getVoltage());
		} catch (Exception e) {
			batteryVoltValue = "Battery Voltage Sensor Not Found";
		}
		
		telemetry.addLine("Motor Port:")
			.addData("Left", motorObj.leftMotor.getPortNumber())
			.addData("Right", motorObj.rightMotor.getPortNumber())
			.addData("Ball", manipulatorObj.manipulatorMotor.getPortNumber());
		
		telemetry.addData("Battery Volts", batteryVoltValue);
		telemetry.addData("Gamepad Info", gamepad1.toString());
    }

	public static final class Manipulator {
		public DcMotorEx manipulatorMotor;
		public double localCatchThrow;
		public static double localBallPower;
		
		public void initManipulator(HardwareMap hwMap) {
			manipulatorMotor = hwMap.get(DcMotorEx.class, "manipulator_motor");
			manipulatorMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
			manipulatorMotor.setDirection(DcMotorSimple.Direction.FORWARD);
		}
		
		public void activate(double catchThrow) {
			localCatchThrow = catchThrow;
			manipulatorMotor.setPower(catchThrow);
		}
			
		public void activateTelemetry(double localCatchThrow, Telemetry telemetry) {
			telemetry.addLine("Ball")
				.addData("Power", "%.2f", localCatchThrow)
				.addData("Amps", "%.2f", manipulatorMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", manipulatorMotor.getVelocity());
				
			if (localCatchThrow > 0.05) {
				telemetry.addData("Right Stick Y","Catch");
			} else if (localCatchThrow < -0.05) {
				telemetry.addData("Right Stick Y","Throw");
			} else {
				telemetry.addData("Right Stick Y","Neutral");
			}
			
			localBallPower = manipulatorMotor.getPower();
		}
	}

    public static final class TwoWheelDrive {
		public static final ElapsedTime stopwatch = new ElapsedTime();
		
		public IMU imu;
        public DcMotorEx leftMotor, rightMotor;
		
        public double localThrottle, localSpin, leftPower, rightPower;
        public double angle, temp_variable, largest, smooth_start_coeff;
        public String direction = "Stopped";
		public static double savedTime, localLeftPower, localRightPower;
		
		public double lastRuntime, currentRuntime, deltaTime;
		public double turnTightnessDegPerLoop, prevStickAngle, deltaAngle;
		
        public void initDrive(HardwareMap hwMap) {
            leftMotor = hwMap.get(DcMotorEx.class, "left_motor");
            rightMotor = hwMap.get(DcMotorEx.class, "right_motor");
            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        }
		
		public void initIMU(HardwareMap hwMap) {
			imu = hwMap.get(IMU.class, "imu");
			IMU.Parameters parameters = new IMU.Parameters(
				new RevHubOrientationOnRobot(
					RevHubOrientationOnRobot.LogoFacingDirection.UP,
					RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
				)
			);
			imu.initialize(parameters);
		}

        public void drive(double throttle, double spin) {
            if (Math.abs(spin) < 0.15) {
                smooth_start_coeff = 10 * Math.abs(spin) - 0.5;
                spin = spin * smooth_start_coeff;
            }

            if (Math.abs(throttle) < 0.15) {
                smooth_start_coeff = 10 * Math.abs(throttle) - 0.5;
                throttle = throttle * smooth_start_coeff;
            }

            if (Math.abs(throttle) < 0.2 || Math.abs(throttle) > 0.85) {
                spin = spin * 0.75;
            }

            localThrottle = throttle;
			localSpin = spin;

            leftPower = throttle + spin;
            rightPower = throttle - spin;

            if (throttle < 0) {
                temp_variable = leftPower;
                leftPower = rightPower;
                rightPower = temp_variable;
            }

            largest = Math.max(Math.abs(leftPower), Math.abs(rightPower));

            if (largest > 1.0) {
                leftPower /= largest;
                rightPower /= largest;
            }

            leftMotor.setPower(leftPower);
            rightMotor.setPower(rightPower);
        }

        public void telemetryMethod(double localThrottle, double localSpin, double leftPower, double rightPower, Telemetry telemetry) { 
			telemetry.addData("Timer(sec)", "%.2f", stopwatch.seconds());
			
			deltaTime = currentRuntime - lastRuntime;
			lastRuntime = currentRuntime;
			
			if (localThrottle != 0) {
				angle = Math.toDegrees(Math.atan2(localSpin, localThrottle));
			} else {
				angle = 0.0;
			}

			deltaAngle = AngleUnit.normalizeDegrees(angle - prevStickAngle);
			prevStickAngle = angle;
			turnTightnessDegPerLoop = imu.getRobotAngularVelocity(AngleUnit.DEGREES).zRotationRate * deltaTime;

            if (Math.abs(localSpin) < 0.05 && localThrottle >= 0.05) {
                direction = "Forward";
            }
            else if (localSpin <= -0.05 && Math.abs(localThrottle) < 0.05) {
                direction = "Spin Left";
            }
            else if (Math.abs(localThrottle) < 0.05 && localSpin >= 0.05) {
                direction = "Spin Right";
            }
            else if (Math.abs(localSpin) < 0.05 && localThrottle <= -0.05) {
                direction = "Reverse";
            }
            else if (localThrottle >= 0.05 && localSpin >= 0.05) {
                direction = "Forward Right";
            }
            else if (localThrottle >= 0.05 && localSpin <= -0.05) {
                direction = "Forward Left";
            }
            else if (localThrottle <= -0.05 && localSpin >= 0.05) {
                direction = "Reverse Right";
            }
            else if (localThrottle <= -0.05 && localSpin <= -0.05) {
                direction = "Reverse Left";
            }
            else if (Math.abs(localThrottle) < 0.05 && Math.abs(localSpin) < 0.05) {
                direction = "Stopped";
            }

			telemetry.addLine("Left:")
				.addData("Power", "%.2f", leftPower)
				.addData("Amps", "%.2f", leftMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", leftMotor.getVelocity());
			
			telemetry.addLine("Right:")
				.addData("Power", "%.2f", rightPower)
				.addData("Amps", "%.2f", rightMotor.getCurrent(CurrentUnit.AMPS))
				.addData("Ticks/s", "%.1f", rightMotor.getVelocity());
			
			telemetry.addLine("Left Stick:")
				.addData("Throttle", "%.2f", localThrottle)
				.addData("Spin", "%.2f", localSpin);
				
			telemetry.addLine("Direction:")
				.addData("IMU Angle", "%.2f", turnTightnessDegPerLoop)
				.addData("Stick Angle", "%.1f", deltaAngle)
				.addData("", "%s", direction);
			
			savedTime = stopwatch.seconds();
			localLeftPower = leftMotor.getPower();
			localRightPower = rightMotor.getPower();
        }
    }
}
