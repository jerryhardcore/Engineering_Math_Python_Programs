package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

@TeleOp(name = "Arcade Drive 2 Wheel", group = "Iterative OpMode")
public class ArcadeDrive2 extends OpMode {
    private final TwoWheelDrive drive = new TwoWheelDrive();

    @Override
    public void init() {
        drive.init(hardwareMap);
        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void start() {
        telemetry.addLine("START");
        telemetry.update();
    }

    @Override
    public void loop() {
        double throttle = -gamepad1.left_stick_y;
        double turn = gamepad1.left_stick_x;
        drive.drive(throttle, turn, telemetry);
    }

    @Override
    public void stop() {
        drive.stop();
        telemetry.addLine("STOP");
        telemetry.update();
    }

    private static final class TwoWheelDrive {
        private DcMotorEx leftMotor;
        private DcMotorEx rightMotor;

        void init(HardwareMap hardwareMap) {
            leftMotor = hardwareMap.get(DcMotorEx.class, "left_motor");
            rightMotor = hardwareMap.get(DcMotorEx.class, "right_motor");

            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        }

        void drive(double throttle, double turn, Telemetry telemetry) {
            throttle = applyDeadzoneAndSmoothing(throttle);
            turn = applyDeadzoneAndSmoothing(turn);

            double leftPower = throttle + turn;
            double rightPower = throttle - turn;
            double largestPower = Math.max(Math.abs(leftPower), Math.abs(rightPower));
            if (largestPower > 1.0) {
                leftPower /= largestPower;
                rightPower /= largestPower;
            }

            leftMotor.setPower(leftPower);
            rightMotor.setPower(rightPower);

            double angle = Math.toDegrees(Math.atan2(throttle, turn));
            double averagePower = (Math.abs(leftPower) + Math.abs(rightPower)) / 2.0;
            telemetry.addData("Throttle", "%.2f", throttle);
            telemetry.addData("Turn", "%.2f", turn);
            telemetry.addData("Left Power", "%.2f", leftPower);
            telemetry.addData("Right Power", "%.2f", rightPower);
            telemetry.addData("Joystick Angle", "%.2f", angle);
            telemetry.addData("Average Motor Power", "%.2f", averagePower);
        }

        void stop() {
            if (leftMotor != null) {
                leftMotor.setPower(0.0);
            }
            if (rightMotor != null) {
                rightMotor.setPower(0.0);
            }
        }

        private double applyDeadzoneAndSmoothing(double input) {
            double magnitude = Math.abs(input);
            if (magnitude < 0.05) {
                return 0.0;
            }
            if (magnitude < 0.15) {
                input *= 10.0 * magnitude - 0.5;
            }
            return input;
        }
    }
}
