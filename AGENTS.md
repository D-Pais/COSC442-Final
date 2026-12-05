The build/test environment of this application is Maven and JUnit 5
The quality inspection tools that should be used to determine if work is considered complete are any applicable JUnit tests, SpotBugs findings (though bug instances marked as low priority may be ignored at your discretion), and PIT mutation tesing.
Preserve existing application behavior unless a request is given that cannot be performed without fundamnetally altering production code.
Do not weaken, remove, or disable test methods to make the application code pass inspection.
Changes made to production code should be clearly and concisely identified for later human review, describing the intent and code changes made.
Do not push or merge changes automatically, except where explicitly requested.
Any changes made, or new code introduced, to test classes or production code should follow the same style as the existing code. Example: if existing JUnit test classes use a setup/teardown structure, potential new test classes should too.
Any added tests should reflect intended behaviour, based primarily on documentation but without discounting common sense, and should not be written to accomodate existing behaviour.