package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name="hey", group="TeleOp")
public class hey extends LinearOpMode {

    DcMotor frontLeft, rearLeft, frontRight, rearRight;

    private static final double DEADZONE = 0.06;
    private static final double SPEED_MULT = 1.0;

    private double servoPos = 0.5;
    private boolean yLast = false;
    private boolean aLast = false;

    private int launchLevel = 0;
    private boolean dpadUpLast = false;
    private boolean dpadDownLast = false;

    private final double[] LAUNCH_SPEED = {0.0, 0.2, 0.4, 0.6, 0.8, 1.0};

    @Override
    public void runOpMode() {

        frontLeft  = hardwareMap.get(DcMotor.class, "left_motor");
        rearLeft   = hardwareMap.get(DcMotor.class, "rearLeft");
        frontRight = hardwareMap.get(DcMotor.class, "right_motor");
        rearRight  = hardwareMap.get(DcMotor.class, "rearRight");

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        rearLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        rearRight.setDirection(DcMotorSimple.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rearLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rearRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        while (opModeIsActive()) {

            // 4-Wheel Mecanum Drive & Strafing
            double y  = -gamepad1.left_stick_y; // Forward / Backward
            double x  =  gamepad1.left_stick_x;  // Strafe Left / Right
            double rx =  gamepad1.right_stick_x; // Rotate Left / Right

            if (Math.abs(y) < DEADZONE) y = 0;
            if (Math.abs(x) < DEADZONE) x = 0;
            if (Math.abs(rx) < DEADZONE) rx = 0;

            x *= 1.1;

            double flPower = y + x + rx;
            double blPower = y - x + rx;
            double frPower = y - x - rx;
            double brPower = y + x - rx;

            double max = Math.max(1.0,
                    Math.max(Math.abs(flPower),
                    Math.max(Math.abs(blPower),
                    Math.max(Math.abs(frPower), Math.abs(brPower)))));

            flPower = (flPower / max) * SPEED_MULT;
            blPower = (blPower / max) * SPEED_MULT;
            frPower = (frPower / max) * SPEED_MULT;
            brPower = (brPower / max) * SPEED_MULT;

            frontLeft.setPower(flPower);
            rearLeft.setPower(blPower);
            frontRight.setPower(frPower);
            rearRight.setPower(brPower);

            // Launcher Speed Levels (D-pad Up / Down)
            boolean dpadUpNow = gamepad1.dpad_up;
            boolean dpadDownNow = gamepad1.dpad_down;

            if (dpadUpNow && !dpadUpLast) launchLevel++;
            if (dpadDownNow && !dpadDownLast) launchLevel--;

            launchLevel = Math.max(0, Math.min(5, launchLevel));

            dpadUpLast = dpadUpNow;
            dpadDownLast = dpadDownNow;

            // Servo Position (Y / A buttons)
            boolean yNow = gamepad1.y;
            boolean aNow = gamepad1.a;

            if (yNow && !yLast) servoPos += 0.1;
            if (aNow && !aLast) servoPos -= 0.1;

            servoPos = Math.max(0.2, Math.min(0.7, servoPos));

            yLast = yNow;
            aLast = aNow;

            // Telemetry
            telemetry.addData("Launcher Level", launchLevel);
            telemetry.addData("Launcher Power", LAUNCH_SPEED[launchLevel]);
            telemetry.addData("Servo Position", "%.2f", servoPos);
            telemetry.update();
        }
    }
}
