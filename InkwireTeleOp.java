package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * This is the TeleOp class for Inkwire-Java-Code.
 * It is used to control the robot during the TeleOp period of the match
 *
 * @author Sarah Ouamou
 * @version 1.0
 * @since 2026-12-03
 * 
 */

@TeleOp(name = "Inkwire TeleOp", group = "Linear Opmode")

public class InkwireTeleOp extends OpMode {

    @Override
    public void init() {
        // Initialize the robot hardware
        // Overriding the init method to initialize our own initialization statement
        telemetry.addData("Hello", "World");

    }

    @Override
    public void loop() {
        // This method will be called repeatedly during the TeleOp period

    }
}
