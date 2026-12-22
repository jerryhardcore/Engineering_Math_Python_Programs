package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

@TeleOp()
public class ArcadeDrive_v3 extends OpMode {

    private final TwoWheelDrive drive = new TwoWheelDrive();

    @Override
    public void init() {
        drive.init(hardwareMap);
        telemetry.addData("Status:", "Initialized");
    }

    @Override
    public void start() {
        telemetry.addLine("START");
        telemetry.update();
    }

    @Override
    public void loop() {
		if (gamepad1.back) {
			requestOpModeStop();
			return;
		}
		
        double spin = gamepad1.left_stick_x;
        double throttle = -gamepad1.left_stick_y;
        drive.drive(throttle, spin, telemetry);
    }

    @Override
    public void stop() {
		telemetry.addLine("STOP");
		
		if (drive.leftMotor != null) {
			drive.leftMotor.setPower(0.0);
			telemetry.addData("Left motor logic power", "%.3f", drive.leftMotor.getPower());
			telemetry.addData("Left motor current", "%.3f", drive.leftMotor.getCurrent(CurrentUnit.MILLIAMPS));
			telemetry.addData("Left motor ticks/second", "%.1f", drive.leftMotor.getVelocity());
		}
		
		if (drive.rightMotor != null) {
			drive.rightMotor.setPower(0.0);
			telemetry.addData("Right motor logic power", "%.3f", drive.rightMotor.getPower());
			telemetry.addData("Right motor current", "%.3f", drive.rightMotor.getCurrent(CurrentUnit.MILLIAMPS));
			telemetry.addData("Right motor ticks/second", "%.1f", drive.rightMotor.getVelocity());
		}
		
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
			
            if (Math.abs(spin) < 0.15) {
                double smooth_start_coeff = 10 * Math.abs(spin) - 0.5;
                spin = spin * smooth_start_coeff;
            }

            if (Math.abs(throttle) < 0.15) {
                double smooth_start_coeff = 10 * Math.abs(throttle) - 0.5;
                throttle = throttle * smooth_start_coeff;
            }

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

            if (leftMotor != null) {
                leftMotor.setPower(leftPower);
				telemetry.addData("Left motor current", "%.3f", leftMotor.getCurrent(CurrentUnit.MILLIAMPS));
				telemetry.addData("Left motor ticks/second", "%.1f", leftMotor.getVelocity());
            }
            if (rightMotor != null) {
                rightMotor.setPower(rightPower);
				telemetry.addData("Right motor current", "%.3f", rightMotor.getCurrent(CurrentUnit.MILLIAMPS));
				telemetry.addData("Right motor ticks/second", "%.1f", rightMotor.getVelocity());
            }

            double average_motor_power = (Math.abs(leftPower) + Math.abs(rightPower)) / 2.0;
			double angle = Math.toDegrees(Math.atan2(spin, throttle));

            telemetry.addData("Throttle", "%.2f", throttle);
            telemetry.addData("Spin", "%.2f", spin);
            telemetry.addData("Left Power", "%.2f", leftPower);
            telemetry.addData("Right Power", "%.2f", rightPower);
            telemetry.addData("Joystick Angle", "%.1f", angle);
            telemetry.addData("average motor power:", "%.2f", average_motor_power);
        }
    }
}
