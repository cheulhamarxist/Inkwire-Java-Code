package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name="yes", group="TeleOp")
public class yes extends LinearOpMode {

    // Drivetrain motors
    DcMotor left_motor, right_motor;
    
    // Mechanism motors
    DcMotor intake_motor, launcher_motor;

    private static final double DEADZONE = 0.08;
    private static final double SPEED_MULT = 1.0;

    // Tune these speeds (from 0.0 to 1.0) for your specific mechanisms
    private static final double INTAKE_SPEED = 1.0;
    private static final double LAUNCHER_SPEED = 1.0;

    @Override
    public void runOpMode() {
        // Initialize hardware
        left_motor     = hardwareMap.get(DcMotor.class, "left_motor");
        right_motor    = hardwareMap.get(DcMotor.class, "right_motor");
        intake_motor   = hardwareMap.get(DcMotor.class, "intake_motor");
        launcher_motor = hardwareMap.get(DcMotor.class, "launcher_motor");

        // Set motor directions
        left_motor.setDirection(DcMotorSimple.Direction.REVERSE);
        right_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        intake_motor.setDirection(DcMotorSimple.Direction.FORWARD);
        launcher_motor.setDirection(DcMotorSimple.Direction.FORWARD);

        // Set drive motors to use encoders
        setDriveMotorMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMotorMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Run intake and launcher without encoders (standard power control)
        intake_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        launcher_motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Brake behavior: BRAKE for drive/intake, FLOAT for launcher so flywheels spin down safely
        left_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        right_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcher_motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        waitForStart();

        while (opModeIsActive()) {
            // ==========================================
            // GAMEPAD 1: DRIVING & INTAKE
            // ==========================================
            double y  = -gamepad1.left_stick_y;  // Forward / Backward
            double rx =  gamepad1.right_stick_x; // Turning

            if (Math.abs(y) < DEADZONE) y = 0;
            if (Math.abs(rx) < DEADZONE) rx = 0;

            double leftPower  = y + rx;
            double rightPower = y - rx;

            double max = Math.max(1.0, Math.max(Math.abs(leftPower), Math.abs(rightPower)));
            leftPower  = (leftPower / max) * SPEED_MULT;
            rightPower = (rightPower / max) * SPEED_MULT;

            left_motor.setPower(leftPower);
            right_motor.setPower(rightPower);

            // Intake controls on Gamepad 1 (Right Bumper = Intake In, Left Bumper = Reverse/Outtake)
            double intakePower = 0.0;
            if (gamepad1.right_bumper) {
                intakePower = INTAKE_SPEED;
            } else if (gamepad1.left_bumper) {
                intakePower = -INTAKE_SPEED;
            }
            intake_motor.setPower(intakePower);

            // ==========================================
            // GAMEPAD 2: LAUNCHER ONLY
            // ==========================================
            // Hold Right Trigger (or 'A' button) on Gamepad 2 to spin the launcher
            double launcherPower = 0.0;
            if (gamepad2.right_trigger > 0.1 || gamepad2.a) {
                launcherPower = LAUNCHER_SPEED;
            }
            launcher_motor.setPower(launcherPower);

            // ==========================================
            // TELEMETRY
            // ==========================================
            telemetry.addData("Drive (L / R)", "%.2f / %.2f", leftPower, rightPower);
            telemetry.addData("Intake Power", "%.2f", intakePower);
            telemetry.addData("Launcher Power", "%.2f", launcherPower);
            telemetry.update();
        }
    }

    private void setDriveMotorMode(DcMotor.RunMode mode) {
        left_motor.setMode(mode);
        right_motor.setMode(mode);
    }
}
