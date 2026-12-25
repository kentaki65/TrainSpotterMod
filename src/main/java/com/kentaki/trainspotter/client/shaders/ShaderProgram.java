package com.kentaki.trainspotter.client.shaders;

import org.lwjgl.opengl.GL20;

public class ShaderProgram {
	private final int programId;

	public ShaderProgram(int programId) {
		this.programId = programId;
	}

	void use(){
		GL20.glUseProgram(programId);
	}

	void setInt(String name, int value) {
		int loc = GL20.glGetUniformLocation(programId, name);
		if (loc != -1) {
			GL20.glUniform1i(loc, value);
		}
	}

	void setFloat(String name, float value) {
		int loc = GL20.glGetUniformLocation(programId, name);
		if (loc != -1) {
			GL20.glUniform1f(loc, value);
		}
	}

	void setFloat2(String name, float value1, float value2) {
		int loc = GL20.glGetUniformLocation(programId, name);
		if (loc != -1) {
			GL20.glUniform2f(loc, value1, value2);
		}
	}

	void setFloat3(String name, float value1, float value2, float value3) {
		int loc = GL20.glGetUniformLocation(programId, name);
		if (loc != -1) {
			GL20.glUniform3f(loc, value1, value2, value3);
		}
	}
}
