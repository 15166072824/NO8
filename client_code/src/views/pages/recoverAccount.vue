<template>
	<div>
		<div class="recover_view">
			<div class="outTitle_view">
				<div class="outTilte">找回账号</div>
			</div>
			<el-form :model="recoverForm" class="recover_form" ref="recoverFormRef">
				<div class="step_view">
					<div class="step" :class="step >= 1 ? 'step_active' : ''">1.输入账号</div>
					<div class="step" :class="step >= 2 ? 'step_active' : ''">2.验证手机</div>
					<div class="step" :class="step >= 3 ? 'step_active' : ''">3.完成找回</div>
				</div>
				
				<div v-if="step == 1" class="step_content">
					<div class="list_item">
						<div class="list_label">账号：</div>
						<input class="list_inp" v-model="recoverForm.zhanghao" placeholder="请输入要找回的账号" />
					</div>
					<div class="btn_view">
						<el-button class="next_btn" type="primary" @click="checkAccount">下一步</el-button>
						<el-button class="back_btn" @click="goBack">返回登录</el-button>
					</div>
				</div>
				
				<div v-if="step == 2" class="step_content">
					<div class="info_view">
						<div class="info_item">
							<span class="info_label">账号：</span>
							<span class="info_value">{{ recoverForm.zhanghao }}</span>
						</div>
						<div class="info_item">
							<span class="info_label">绑定手机：</span>
							<span class="info_value">{{ maskedShouji }}</span>
						</div>
						<div class="info_item" v-if="remainDays > 0">
							<span class="info_label">剩余找回时间：</span>
							<span class="info_value remain_days">{{ remainDays }}天</span>
						</div>
					</div>
					<div class="list_item">
						<div class="list_label">手机号：</div>
						<input class="list_inp" v-model="recoverForm.shouji" placeholder="请输入绑定的手机号" />
					</div>
					<div class="list_item code_item">
						<div class="list_label">验证码：</div>
						<input class="list_inp code_inp" v-model="recoverForm.code" placeholder="请输入验证码" />
						<el-button class="code_btn" type="success" :disabled="countdown > 0" @click="sendCode">
							{{ countdown > 0 ? countdown + 's' : '获取验证码' }}
						</el-button>
					</div>
					<div class="btn_view">
						<el-button class="prev_btn" @click="step = 1">上一步</el-button>
						<el-button class="next_btn" type="primary" @click="recoverAccount">确认找回</el-button>
					</div>
				</div>
				
				<div v-if="step == 3" class="step_content success_content">
					<div class="success_icon">✓</div>
					<div class="success_text">账号找回成功！</div>
					<div class="success_tip">您的账号已恢复正常，请重新登录</div>
					<div class="btn_view">
						<el-button class="login_btn" type="primary" @click="goBack">立即登录</el-button>
					</div>
				</div>
			</el-form>
		</div>
	</div>
</template>
<script setup>
	import {
		ref,
		computed,
		getCurrentInstance,
	} from 'vue';
	import {
		useRouter
	} from 'vue-router';
	const router = useRouter()
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	
	const step = ref(1)
	const recoverForm = ref({
		zhanghao: '',
		shouji: '',
		code: ''
	})
	const remainDays = ref(0)
	const countdown = ref(0)
	const maskedShouji = computed(() => {
		if (recoverForm.value.shouji) {
			return recoverForm.value.shouji.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
		}
		return ''
	})
	
	const checkAccount = () => {
		if (!recoverForm.value.zhanghao) {
			context?.$toolUtil.message('请输入账号', 'error')
			return
		}
		context?.$http({
			url: 'yonghu/checkRecoverable',
			method: 'get',
			params: {
				zhanghao: recoverForm.value.zhanghao
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				recoverForm.value.shouji = res.data.shouji || ''
				remainDays.value = res.data.remainDays || 0
				step.value = 2
			} else {
				context?.$toolUtil.message(res.data.msg || '账号不存在或不可找回', 'error')
			}
		})
	}
	
	const sendCode = () => {
		if (!recoverForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'error')
			return
		}
		context?.$http({
			url: 'yonghu/sendRecoverCode',
			method: 'get',
			params: {
				zhanghao: recoverForm.value.zhanghao,
				shouji: recoverForm.value.shouji
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				context?.$toolUtil.message('验证码已发送，请查看控制台获取验证码(模拟)', 'success')
				countdown.value = 60
				const timer = setInterval(() => {
					countdown.value--
					if (countdown.value <= 0) {
						clearInterval(timer)
					}
				}, 1000)
			} else {
				context?.$toolUtil.message(res.data.msg || '发送验证码失败', 'error')
			}
		})
	}
	
	const recoverAccount = () => {
		if (!recoverForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'error')
			return
		}
		if (!recoverForm.value.code) {
			context?.$toolUtil.message('请输入验证码', 'error')
			return
		}
		context?.$http({
			url: 'yonghu/recoverAccount',
			method: 'get',
			params: {
				zhanghao: recoverForm.value.zhanghao,
				shouji: recoverForm.value.shouji,
				code: recoverForm.value.code
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				step.value = 3
			} else {
				context?.$toolUtil.message(res.data.msg || '找回账号失败', 'error')
			}
		})
	}
	
	const goBack = () => {
		router.push('/login')
	}
</script>

<style lang="scss" scoped>
	.recover_view {
		min-height: 100vh;
		position: relative;
		background: url(http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg) no-repeat center center / cover;
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		
		.outTitle_view {
			display: flex;
			align-items: center;
			padding: 0px 0px 20px;
			margin: 0 40% 0 0;
			
			.outTilte {
				color: #333;
				font-size: 26px;
				font-weight: 600;
			}
		}
		
		.recover_form {
			width: 600px;
			margin: 20px 40% 40px 0;
			padding: 30px 60px 30px 20px;
			display: flex;
			flex-wrap: wrap;
			justify-content: center;
			border-radius: 10px;
			background: #fff;
			border: 10px solid #ddd;
		}
		
		.step_view {
			width: 100%;
			display: flex;
			justify-content: space-between;
			margin-bottom: 30px;
			
			.step {
				flex: 1;
				text-align: center;
				padding: 10px 0;
				background: #f5f5f5;
				color: #999;
				font-size: 14px;
				
				&:not(:last-child) {
					margin-right: 10px;
				}
				
				&.step_active {
					background: var(--theme);
					color: #fff;
				}
			}
		}
		
		.step_content {
			width: 100%;
		}
		
		.list_item {
			display: flex;
			align-items: center;
			width: 100%;
			margin: 0px 0px 20px;
			
			.list_label {
				width: 120px;
				text-align: right;
				font-size: 16px;
				color: #333;
			}
			
			.list_inp {
				height: 36px;
				line-height: 36px;
				border: none;
				border-bottom: 1px solid rgb(221, 221, 221);
				padding: 0px 10px;
				flex: 1;
				font-size: 16px;
				outline: none;
				
				&:focus {
					border-bottom-color: var(--theme);
				}
			}
			
			&.code_item {
				.code_inp {
					flex: 1;
				}
				
				.code_btn {
					margin-left: 10px;
					min-width: 100px;
				}
			}
		}
		
		.info_view {
			background: #f9f9f9;
			padding: 15px;
			border-radius: 5px;
			margin-bottom: 20px;
			
			.info_item {
				display: flex;
				margin-bottom: 10px;
				
				&:last-child {
					margin-bottom: 0;
				}
				
				.info_label {
					color: #666;
					width: 100px;
				}
				
				.info_value {
					color: #333;
					
					&.remain_days {
						color: #e6a23c;
						font-weight: bold;
					}
				}
			}
		}
		
		.btn_view {
			width: 100%;
			display: flex;
			justify-content: center;
			padding-left: 120px;
			margin-top: 20px;
			
			.next_btn, .prev_btn, .back_btn, .login_btn {
				margin: 0 10px;
				min-width: 100px;
			}
		}
		
		.success_content {
			text-align: center;
			padding: 30px 0;
			
			.success_icon {
				width: 80px;
				height: 80px;
				line-height: 80px;
				font-size: 40px;
				color: #fff;
				background: #67c23a;
				border-radius: 50%;
				margin: 0 auto 20px;
			}
			
			.success_text {
				font-size: 24px;
				color: #333;
				margin-bottom: 10px;
			}
			
			.success_tip {
				color: #999;
				font-size: 14px;
				margin-bottom: 20px;
			}
		}
	}
</style>
