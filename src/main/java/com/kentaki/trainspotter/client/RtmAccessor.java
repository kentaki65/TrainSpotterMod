package com.kentaki.trainspotter.client;

import net.minecraft.entity.Entity;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class RtmAccessor {
	private enum Status { UNTRIED, READY, UNAVAILABLE }
	private static Status status = Status.UNTRIED;

	private static Class<?> trainClass;
	private static Method getResourceStateMethod;
	private static Method getResourceSetMethod;
	private static Field trainDistance;

	private static boolean firstTry = true;

	private static void init(){
		try {
			RtmAccessor.trainClass = Class.forName("jp.ngt.rtm.entity.train.EntityTrainBase");

			getResourceStateMethod = trainClass.getMethod("getResourceState");
			getResourceSetMethod = getResourceStateMethod.getReturnType().getMethod("getResourceSet");

			Class<?> configClass = Class.forName("jp.ngt.rtm.modelpack.cfg.TrainConfig");
			trainDistance = configClass.getField("trainDistance");

			status = Status.READY;
		} catch (ClassNotFoundException | NoSuchMethodException | NoSuchFieldException e) {
			status = Status.UNAVAILABLE;
			if(!(e instanceof ClassNotFoundException)) e.printStackTrace();
		}
	}

	public static boolean isTrain(Entity entity){
		if(status == Status.UNTRIED) init();
		return status == Status.READY && trainClass.isInstance(entity);
	}

	public static float getTrainDistance(Entity entity){
		try {
			Object state = getResourceStateMethod.invoke(entity);
			Object set =  getResourceSetMethod.invoke(state);

			Object config = set.getClass().getMethod("getConfig").invoke(set);
			return trainDistance.getFloat(config);
		} catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
			if(firstTry){
				System.out.println(e);
				firstTry = false;
			}
			return 10;
		}
	}
}
