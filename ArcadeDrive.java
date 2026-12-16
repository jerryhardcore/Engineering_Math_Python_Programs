package org.firstinspires.ftc.robotcontroller.external.samples;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

//Two wheel drive
//Οδήγηση με δύο μοτέρ 
//Γεράσιμος Χριστοφύλλης

@TeleOp(name = "Arcade Drive", group = "Iterative Opmode")
public class ArcadeDrive extends OpMode {
    private final TwoWheelDrive drive = new TwoWheelDrive();

    @Override
    public void init() {
        drive.init(hardwareMap, telemetry);
        telemetry.addData("Status", "Initialized");
    }

    @Override
    public void init_loop() {
    }

    @Override
    public void start() {
        telemetry.addLine("START");
        telemetry.update();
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
        telemetry.addLine("STOP");
        telemetry.update();
    }

    public static final class TwoWheelDrive {
        private DcMotorEx leftMotor;
        private DcMotorEx rightMotor;

        public void init(HardwareMap hwMap, Telemetry telemetry) {
            rightMotor = hwMap.get(DcMotorEx.class, "right_motor");
            leftMotor = hwMap.get(DcMotorEx.class, "left_motor");
            rightMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            leftMotor.setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);

            leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
            rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);
            telemetry.addData("Status", "Initialized");
        }

        public void drive(double throttle, double spin, Telemetry telemetry) {
            // Apply deadzone and smooth acceleration curves before computing motor power
            double absSpin = Math.abs(spin);
            if (absSpin < 0.05) {
                spin = 0.0;
            } else if (absSpin < 0.15) {
                double smooth_start_coeff = 10 * absSpin - 0.5;
                spin = spin * smooth_start_coeff;
            }

            double absThrottle = Math.abs(throttle);
            if (absThrottle < 0.05) {
                throttle = 0.0;
            } else if (absThrottle < 0.15) {
                double smooth_start_coeff = 10 * absThrottle - 0.5;
                throttle = throttle * smooth_start_coeff;
            }

            double leftPower = throttle + spin;
            double rightPower = throttle - spin;
            double largest = Math.max(Math.abs(leftPower), Math.abs(rightPower));

            if (largest > 1.0) {
                leftPower /= largest;
                rightPower /= largest;
            }

            if (leftMotor != null) leftMotor.setPower(leftPower);
            if (rightMotor != null) rightMotor.setPower(rightPower);

            double angle = Math.toDegrees(Math.atan2(throttle, spin));
            double average_motor_power = (Math.abs(leftPower) + Math.abs(rightPower)) / 2.0;

            telemetry.addData("Throttle", "%.2f", throttle);
            telemetry.addData("Turn", "%.2f", spin);
            telemetry.addData("Left Power", "%.2f", leftPower);
            telemetry.addData("Right Power", "%.2f", rightPower);
            telemetry.addData("Joystick Angle", "%.2f", angle);
            telemetry.addData("average motor power:", "%.2f", average_motor_power);
        }

        public void stop() {
            if (leftMotor != null) {
                leftMotor.setPower(0.0);
            }
            if (rightMotor != null) {
                rightMotor.setPower(0.0);
            }
        }
    }
}
