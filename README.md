# Atlassian Agent

#### Support (almost any version, include 8.0):
* JIRA Software [FAQ](doc/JIRA_FAQ.md)
* JIRA Core
* JIRA Service Desk
* JIRA plugin: Capture
* JIRA plugin: Training
* JIRA plugin: Portfolio
* Confluence [Windows特别注意](doc/Confluence_FAQ.md)
* Confluence plugin: Questions
* Confluence plugin: Team Calendars
* Bamboo [FAQ](doc/Bamboo_FAQ.md)
* Bitbucket [FAQ](doc/Bitbucket_FAQ.md)
* FishEye [FAQ](doc/FishEye_Crucible_FAQ.md)
* Crowd [FAQ](doc/Crowd_FAQ.md)
* Crucible [FAQ](doc/FishEye_Crucible_FAQ.md)
* Third party plugins


### Advantage
* Supports almost all Atlassian products, and supports plug-ins (including third-party plug-ins in the plug-in market).
* DataCenter mode is supported.
* Compared with traditional cracks, you can easily upgrade your service without having to crack again.
* Provide java-based command line keygen, which is more convenient to use in the terminal environment.
* Open source projects, you know what you did when you cracked.


### Latest build version:
[atlassian-agent-jar-with-dependencies.jar](https://bamboo.hosttweb.com/artifact/AA-AA/OR/build-latest/jar/atlassian-agent-jar-with-dependencies.jar)

## Instructions for use

# If using Docker-Compose:
* Follow similarly to: [Haxqer's Jira example](https://github.com/haxqer/jira/blob/rm/docker-compose.yml)

# Helm Chart (E.G Atlassian DC Helm Chart):
* Edit values.yaml (be sure to place the .jar file in the location, may need to deploy first, then edit chart to include the agent after putting the file there):
Include jvmargs:
```
...
  additionalBundledPlugins: []
  additionalEnvironmentVariables: []
  additionalJvmArgs:
    - '-javaagent:/var/agent/atlassian-agent-jar-with-dependencies.jar'
```
* Alternatively, build a Dockerfile image with the dependency included   