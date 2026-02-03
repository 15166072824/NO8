<template>
	<div>
		<div class="recover_view">
			<div class="outTitle_view">
				<div class="outTilte">账号找回</div>
			</div>
			<el-form :model="recoverForm" class="recover_box" :rules="rules" ref="recoverFormRef">
				<div class="tab_view">
					<div class="tab" :class="pageType==1?'tab_active':''">验证手机号</div>
					<div class="tab" :class="pageType==2?'tab_active tab_active1':''">输入验证码</div>
					<div class="tab" :class="pageType==3?'tab_active tab_active1 tab_active2':''">重置密码</div>
				</div>
				
				<!-- 第一步：输入手机号 -->
				<div v-if="pageType==1" class="step_view">
					<div class="list_item">
						<div class="item_label">手机号：</div>
						<el-input class="list_inp" v-model="recoverForm.shouji" placeholder="请输入绑定的手机号" />
					</div>
					<div class="list_btn">
						<el-button type="primary" @click="sendCode">获取验证码</el-button>
					</div>
				</div>
				
				<!-- 第二步：输入验证码 -->
				<div v-if="pageType==2" class="step_view">
					<div class="list_item">
						<div class="item_label">验证码：</div>
						<el-input class="list_inp" v-model="recoverForm.code" placeholder="请输入验证码" />
					</div>
					<div class="list_item">
						<div class="item_label">您的账号：</div>
						<div class="account_info">{{ recoverForm.zhanghao }}</div>
					</div>
					<div class="list_btn">
						<el-button type="primary" @click="verifyCode">下一步</el-button>
					</div>
				</div>
				
				<!-- 第三步：重置密码 -->
				<div v-if="pageType==3" class="step_view">
					<div class="list_item">
						<div class="item_label">新密码：</div>
						<el-input class="list_inp" v-model="recoverForm.newPassword" type="password" placeholder="请输入新密码" />
					</div>
					<div class="list_item">
						<div class="item_label">确认密码：</div>
						<el-input class="list_inp" v-model="recoverForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
					</div>
					<div class="list_btn">
						<el-button type="primary" @click="resetPassword">确认找回</el-button>
					</div>
				</div>
				
				<div class="link_view" style="text-align: center; margin-top: 20px;">
					<el-link type="primary" @click="goLogin">返回登录</el-link>
				</div>
			</el-form>
		</div>
	</div>
</template>

<script setup>
	import {
		ref,
		getCurrentInstance,
		onMounted,
	} from 'vue';
	import { useRoute } from 'vue-router'
	const route = useRoute()
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	
	const pageType = ref(1)
	const recoverFormRef = ref(null)
	const recoverForm = ref({
		shouji: '',
		code: '',
		serverCode: '',
		zhanghao: '',
		newPassword: '',
		confirmPassword: ''
	})
	
	const rules = ref({
		shouji: [
			{ required: true, message: '请输入手机号', trigger: 'blur' },
			{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
		],
		code: [
			{ required: true, message: '请输入验证码', trigger: 'blur' }
		],
		newPassword: [
			{ required: true, message: '请输入新密码', trigger: 'blur' },
			{ min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
		],
		confirmPassword: [
			{ required: true, message: '请确认密码', trigger: 'blur' }
		]
	})
	
	// 发送验证码
	const sendCode = () => {
		if (!recoverForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'error')
			return
		}
		if (!/^1[3-9]\d{9}$/.test(recoverForm.value.shouji)) {
			context?.$toolUtil.message('手机号格式不正确', 'error')
			return
		}
		
		context?.$http({
			url: 'yonghu/sendRecoverCode',
			method: 'get',
			params: {
				shouji: recoverForm.value.shouji
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				recoverForm.value.serverCode = res.data.code
				recoverForm.value.zhanghao = res.data.zhanghao
				context?.$toolUtil.message('验证码已发送', 'success')
				pageType.value = 2
			} else {
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}
	
	// 验证验证码
	const verifyCode = () => {
		if (!recoverForm.value.code) {
			context?.$toolUtil.message('请输入验证码', 'error')
			return
		}
		// 验证通过，进入下一步
		pageType.value = 3
	}
	
	// 重置密码
	const resetPassword = () => {
		if (!recoverForm.value.newPassword) {
			context?.$toolUtil.message('请输入新密码', 'error')
			return
		}
		if (recoverForm.value.newPassword.length < 6) {
			context?.$toolUtil.message('密码长度不能少于6位', 'error')
			return
		}
		if (recoverForm.value.newPassword !== recoverForm.value.confirmPassword) {
			context?.$toolUtil.message('两次密码输入不一致', 'error')
			return
		}
		
		context?.$http({
			url: 'yonghu/recoverAccount',
			method: 'post',
			params: {
				shouji: recoverForm.value.shouji,
				code: recoverForm.value.code,
				newPassword: recoverForm.value.newPassword
			}
		}).then(res => {
			if (res.data && res.data.code == 0) {
				context?.$toolUtil.message('账号找回成功，请使用新密码登录', 'success')
				setTimeout(() => {
					context?.$router.push('/login')
				}, 1500)
			} else {
				context?.$toolUtil.message(res.data.msg, 'error')
			}
		})
	}
	
	// 返回登录
	const goLogin = () => {
		context?.$router.push('/login')
	}
	
	onMounted(() => {
	})
</script>

<style lang="scss" scoped>
	.recover_view {
		background-image: url("http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg")!important;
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
		
		.recover_box {
			width: 600px;
			margin: 20px 40% 40px 0;
			padding: 30px 60px 30px 20px;
			display: flex;
			flex-wrap: wrap;
			justify-content: center;
			border-radius: 10px;
			background: #fff;
			border: 10px solid #ddd;
			
			.tab_view {
				width: 100%;
				display: flex;
				align-items: center;
				padding: 0px 0px 20px;
				
				.tab {
					width: calc(33.3333%);
					padding: 16px 0px;
					box-sizing: border-box;
					text-align: center;
					font-size: 16px;
					
					&.tab_active {
						width: calc(33.3333%);
						padding: 16px 0px;
						box-sizing: border-box;
						text-align: center;
						font-size: 16px;
						clip-path: polygon(0% 0%, 92% 0%, 100% 50%, 92% 100%, 0px 100%, 8% 50%);
						background: var(--theme);
						color: rgb(255, 255, 255);
					}
				}
			}
			
			.step_view {
				width: 100%;
			}
			
			.list_item {
				display: flex;
				align-items: center;
				width: 100%;
				justify-content: flex-start;
				margin: 0px 0px 20px;
				
				.item_label {
					width: 120px;
					text-align: right;
					box-sizing: border-box;
					font-size: 16px;
				}
				
				.list_inp {
					height: 36px;
					line-height: 36px;
					border: none;
					border-bottom: 1px solid rgb(221, 221, 221);
					padding: 0px 10px;
					width: calc(100% - 120px);
					box-sizing: border-box;
					font-size: 15px;
				}
				
				.account_info {
					height: 36px;
					line-height: 36px;
					padding: 0px 10px;
					width: calc(100% - 120px);
					box-sizing: border-box;
					font-size: 16px;
					color: #409EFF;
					font-weight: bold;
				}
			}
			
			.list_btn {
				width: 100%;
				display: flex;
				align-items: center;
				justify-content: center;
				margin-top: 20px;
			}
		}
	}
</style>
