# Utibot
Discord bot for easily hosting programing competitions

## Requirements
- Docker engine installed locally and accessible (there may be ways to use remote instances but that is not explicitly supported)
- Java 21 or newer

# Setup
1. Create a Discord server for the competition
2. Create a discord bot and copy the bot token
3. Add the bot to your discord server, make sure to give the bot the following permissions: 
   1. VIEW_CHANNELS
   2. MANAGE_CHANNELS
   3. MANAGE_ROLES
   4. CHANGE_NICKNAME
   5. MANAGE_NICKNAMES
   6. SEND_MESSAGES_AND_CREATE_POSTS
   7. EMBED_LINKS
   8. ATTACH_FILES
   9. MANAGE_MESSAGES
   10. BYPASS_SLOWMODE
4. Save your bot token in the environment variable `TOKEN`
5. Run the bot application `java -jar utibot-<version>.jar`  
   This will cause the application to initialize necessary data files and start generating the required docker images. This can take some time, so while that progresses, proceed to the next step.
6. Edit the generated `config.json` file
   1. Copy the ID of the Discord server the competition will be in
   2. In the config file, pate the server id into the field named `server-id` (replacing the 0 that is there)
   3. Edit the `register-message` string. The new content of this string will be displayed to all users when they join the Discord server. Note: this does support most Markdown formatting
   4. (OPTIONAL) Change the value of `single-subjective-message` if you don't want the bot to remove old submission for subjective problems when a team submits a new one.
   5. (OPTIONAL) Change the value of `save-best-auto-submissions` if you don't
   want the bot to save the best submissions teams have made for auto scored 
   problems in a private channel 
   6. DO NOT touch the rest of this file, it will automatically be updated as the bot sets the server up.
   7. Save and close the config file.
7. Wait for an error message to appear in the log that says: `A valid server id was not provided in the config file!` If you see a different error, you have a problem
8. Run the application again (now with the updated config file) it should start up fairly fast now.
9. In the discord server, run the `/setup` command

## Bot / Competition administration
All people who will be judging subjective problems or adding/editing problems themselves will need to have a role with the ADMINISTRATOR permission.

The competition must be manually started by an administrator running the `/start` command. Once this is done, all the problems will be posted in the problems channel.  
To end the competition (prevent new submissions) an admin needs to run the `/end` command

This bot supports 2 types of competition problems. Automatically scored, and subjectively scored. 
#### Automatic Problems
Whenever someone submits a response for an automatically scored problem, the bot will run their submission inside a docker container and return a score to the user along with the output of the judging program.   
The execution and judging of a submission is hard limited at 1 minute.   
Automatically scored problems are scored by a judging Python program. The judging program is expected to take the command required to launch the user program as command line parameters. It is then expected that the user program will be executed as many times as is necessary to produce the complete required score. After the scoring has concluded,the judge program is expected to print 2 things to standard output. 1. an integer representing the total score of user submission. 2. The name of a file where the annotated output of the user program can be found. An example judging program is below
```python
'''
Example Uitbot judging program
This "challenge" is to simply print the larget integer
'''

import subprocess 
import sys
import tempfile

def judge(output_from_solution_program):
    score = int(output_from_solution_program)
    return score

def print_usage():
    print("Usage:\t", sys.argv[0], "<solution_program_path> <solution_program_args>")

'''
Runs a program, providing input file through stdin pipe
and capturing stdout pipe to judge output of program.
'''
def run_program(program_path, input_data, *args):
    if args:
        popen_args = [program_path, *args]
    else:
        popen_args = [program_path]
        
    process = subprocess.Popen(popen_args,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            universal_newlines=True)


    output, _ = process.communicate(timeout=30)
    return output

def main():
    if len(sys.argv) < 2:
        print_usage()
        sys.exit(1)
    
    #create the tmp file where user program output will be saved
    out_file = tempfile.NamedTemporaryFile(dir=".", prefix="run_", suffix=".txt", delete=False)
    
    score = 0        
    output = ""

    program_path = sys.argv[1]
    program_args = sys.argv[2:]

    # run the user submission 
    if len(program_args) > 0:
        #if the supplied program was multiple arguments (line a python script)
        output = run_program(program_path, "", *program_args)
    else:
        #if the supplied program was only a single argument (an executable file)
        output = run_program(program_path, "")

    # Process the captured output here and print the associated score
    score = int(judge(output))
    
    #print(output)
    out_file.write(f'w/ score: {score} -----\n'.encode())
    out_file.write(output.encode())

    
    #print both the score and the name of the file to read for program output
    print(score, out_file.name)
    out_file.close()


if __name__ == "__main__":
    main()
```

#### Subjective Problems
Whenever someone submits a response for a subjective problem, their submission will be sent to the corresponding problem scoring channel (only accessible by the admins). If `single-subjective-message` is enabled, their previous submission will be removed. It is then up to the judges to score their submission. The official score can be entered by clicking on the score button underneath the submitted file.


# Commands

| Command | Who can use it | When can it be used | Description | Options |
|---|---|---|---|---|
| /setup  | Admins  | When the server is not set up | Sets the server up for the competition | None  |
| /shutdown | Admins  | Any time  | Turns the bot off, termiating the applciation  | None  |
| /reset  | Admins  | When the server is set up  | Returns the server to "factrory settings"  | None  |
| /team  | Players  | When the server is set up  | Allows players to make and leave teams as well as chech the team status  | create \| leave \| list \| invite \| rank  |
| /problem  | Admins  | When the server is set up  | created and manage competition problems  | add \| delete \| preview \| (edit name \| higher-is-better \| info-file \| judge-program) |
| /submit  | Players  | While the competion is runnning  | Submit a response for a problem  | Problem  |
| /problems  | Everyone  | While the competion is runnning  | Lists all the avaible problems  | None  |
| /leaderboard  | Everyone  | After the competion has started  | Display the rand of all teams  | None  |
| /start  | Admins  | When the competition is not running  | Start the comptition, releasing the problems  | None  |
| /end        | Admins  | After the competion has started  | End the competition, preventing new submitions  | None  |



# Building
1. Clone this repo
2. Configure Gradle to use JDK 21 or newer
3. Run `./gradlew shadowJar`
4. Retrieve the result binary from `./build/libs/`




### How to create a discord bot

1. Create the Bot Application=
   1. Go to the [Discord Developer Portal](https://docs.discord.com/developers/intro) and sign in with your Discord account.
   2. Click New Application, enter a name, and create it.
   3. Open the Bot tab to configure its username, avatar, and Privileged Gateway Intents (such as Message Content Intent if your bot reads message text).
   4. Reset and copy your Bot Token make sure you do not share this with anyone

2. Invite the Bot to a Server
   1. Set up installation options or use the OAuth2 URL generator with the bot scope and `applications.commands`.
   2. Choose only the permissions your bot needs.
   3. Open the generated invite link and authorize the bot on your server