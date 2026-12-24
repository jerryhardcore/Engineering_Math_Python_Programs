package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp()
public class ArcadeDrive_v3 extends OpMode {

    private final TwoWheelDrive motorObj = new TwoWheelDrive();

    @Override
    public void init() {
        motorObj.init(hardwareMap);
        telemetry.addData("Status:", "Initialized");

        telemetryMethodINIT();

        telemetry.update();
    }

    @Override
    public void start() {
        telemetry.addLine("START");

        telemetryMethodINIT();

        telemetry.update();
    }

    @Override
    public void loop() {
        double spin = gamepad1.left_stick_x;
        double throttle = -gamepad1.left_stick_y;

        motorObj.drive(throttle, spin);
        motorObj.telemetryMethod(motorObj.throttle, motorObj.spin, motorObj.leftPower, motorObj.rightPower, telemetry);
    }

    @Override
    public void stop() {
        telemetry.addLine("STOP");
		telemetry.addLine("Showing Last Exit Data For Diagnostics");

        motorObj.leftMotor.setPower(0.0);
        motorObj.rightMotor.setPower(0.0);
		
		telemetryMethodINIT();
        motorObj.telemetryMethod(motorObj.throttle, motorObj.spin, motorObj.leftPower, motorObj.rightPower, telemetry);
		
        telemetry.update();
    }

    public void telemetryMethodINIT() {
		telemetry.addData("Gamepad Info", gamepad1.toString());
		
		Object leftMotorPortValue;
		Object rightMotorPortValue;
		
		try {
			leftMotorPortValue = motorObj.leftMotor.getPortNumber();
		} catch (Exception e) {
			leftMotorPortValue = "Left Motor Port Number Not Found";
		}
		
		try {
			rightMotorPortValue = motorObj.rightMotor.getPortNumber();
		} catch (Exception e) {
			rightMotorPortValue = "Right Motor Port Number Not Found";
		}
		
        telemetry.addData("Left Motor Port", leftMotorPortValue);
        telemetry.addData("Right Motor Port", rightMotorPortValue);
    }

    public final class TwoWheelDrive {
        public DcMotorEx leftMotor, rightMotor;
        public double throttle, spin, leftPower, rightPower;
        public double angle = 0, temp_variable, largest, smooth_start_coeff;
        public String direction = "Stopped";

        public void init(HardwareMap hwMap) {
            leftMotor = hwMap.get(DcMotorEx.class, "left_motor");
            rightMotor = hwMap.get(DcMotorEx.class, "right_motor");
            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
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

            this.throttle = throttle;
            this.spin = spin;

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

        public void telemetryMethod(double throttle, double spin, double leftPower, double rightPower, Telemetry telemetry) { 
			if (throttle != 0 && spin != 0) {
				if (throttle >= 0) {
					angle = Math.toDegrees(Math.atan2(spin, throttle));
				} else {
					angle = Math.toDegrees(Math.atan2(spin, -throttle));
				}
			} else {
				angle = 0;
			}

            if (Math.abs(spin) < 0.05 && throttle >= 0.05) {
                direction = "Forward";
            }
            else if (spin <= 0.05 && Math.abs(throttle) < 0.05) {
                direction = "Spin Left";
            }
            else if (Math.abs(throttle) < 0.05 && spin >= 0.05) {
                direction = "Spin Right";
            }
            else if (Math.abs(spin) < 0.05 && throttle <= 0.05) {
                direction = "Reverse";
            }
            else if (throttle >= 0.05 && spin >= 0.05) {
                direction = "Forward Right";
            }
            else if (throttle >= 0.05 && spin <= 0.05) {
                direction = "Forward Left";
            }
            else if (throttle <= 0.05 && spin >= 0.05) {
                direction = "Reverse Right";
            }
            else if (throttle <= 0.05 && spin <= 0.05) {
                direction = "Reverse Left";
            }
            else if (Math.abs(throttle) < 0.05 && Math.abs(spin) < 0.05) {
                direction = "Stopped";
            }

			telemetry.addData("Left logic Power", "%.2f", leftPower);
			telemetry.addData("Left motor current", "%.3f", leftMotor.getCurrent(CurrentUnit.AMPS));
			telemetry.addData("Left motor ticks/second", "%.1f", leftMotor.getVelocity());
			
			telemetry.addData("Right logic Power", "%.2f", rightPower);
			telemetry.addData("Right motor current", "%.3f", rightMotor.getCurrent(CurrentUnit.AMPS));
			telemetry.addData("Right motor ticks/second", "%.1f", rightMotor.getVelocity());
         
            telemetry.addData("Throttle", "%.2f", throttle);
            telemetry.addData("Spin", "%.2f", spin);
            telemetry.addData("Joystick Angle", "%.1f", angle);
            telemetry.addData("Direction:", "%s", direction);
        }
    }
}
