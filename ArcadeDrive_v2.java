package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

@TeleOp()
public class ArcadeDrive_v2 extends OpMode {
    private final TwoWheelDrive drive = new TwoWheelDrive();

    @Override
	public void init() {
		drive.init(hardwareMap); 
		telemetry.addData("Status", "Initialized");
	}
	
    @Override 
	public void start() {
		reportState("START");
	}
	
    @Override 
	public void loop() {
		double spin = gamepad1.left_stick_x;
		double throttle = -gamepad1.left_stick_y;
		drive.drive(throttle, spin, telemetry);
    }
	
    @Override 
	public void stop() {
		drive.stop(); 
		reportState("STOP"); 
	}
	
    private void reportState(String state) {
		telemetry.addLine(state);
		telemetry.update();
	}

    public static final class TwoWheelDrive {
        private DcMotorEx leftMotor, rightMotor;

        public void init(HardwareMap hwMap) {
            leftMotor = hwMap.get(DcMotorEx.class, "left_motor");
            rightMotor = hwMap.get(DcMotorEx.class, "right_motor");
            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        }

        public void drive(double throttle, double spin, Telemetry telemetry) {
            double absSpin = Math.abs(spin);
            spin = smoothInput(spin, absSpin);

            double absThrottle = Math.abs(throttle);
            throttle = smoothInput(throttle, absThrottle);

            double leftPower = throttle + spin;
            double rightPower = throttle - spin;
			
			if (throttle < 0) {
				double temp_variable = leftPower;
				leftPower = rightPower;
				rightPower = temp_variable;
			}
			
            double largest = Math.max(Math.abs(leftPower), Math.abs(rightPower));

            if (largest > 1.0) {
                leftPower /= largest;
                rightPower /= largest;
            }

            setMotorPowers(leftPower, rightPower);

            double angle = Math.toDegrees(Math.atan2(throttle, spin));
            double average_motor_power = (Math.abs(leftPower) + Math.abs(rightPower)) / 2.0;

            telemetry.addData("Throttle", "%.2f", throttle);
            telemetry.addData("Spin", "%.2f", spin);
            telemetry.addData("Left Power", "%.2f", leftPower);
            telemetry.addData("Right Power", "%.2f", rightPower);
            telemetry.addData("Joystick Angle", "%.2f", angle);
            telemetry.addData("average motor power:", "%.2f", average_motor_power);
        }

        private double smoothInput(double input, double absInput) {
			return absInput < 0.15 ? input * absInput / 0.15 : input;
		}
		
        private void setMotorPowers(double leftPower, double rightPower) {
			if (leftMotor != null) leftMotor.setPower(leftPower);
			if (rightMotor != null) rightMotor.setPower(rightPower);
		}
		
        public void stop() {
			setMotorPowers(0.0, 0.0);
		}
    }
}
